package com.taskflow.service;

import com.taskflow.domain.entity.Project;
import com.taskflow.domain.entity.User;
import com.taskflow.domain.repository.ProjectRepository;
import com.taskflow.domain.repository.UserRepository;
import com.taskflow.dto.request.CreateProjectRequest;
import com.taskflow.dto.response.ProjectResponse;
import com.taskflow.exception.BusinessException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.exception.UnauthorizedException;
import com.taskflow.mapper.ProjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMapper projectMapper;

    // @Cacheable: armazena resultado em cache para evitar consultas repetidas
    @Cacheable(value = "projects", key = "#user.id")
    @Transactional(readOnly = true)
    public List<ProjectResponse> findAllByUser(User user) {
        return projectMapper.toResponseList(projectRepository.findAllByUser(user));
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(Long id, User user) {
        var project = findProjectOrThrow(id);
        if (!project.isMember(user) && !user.isAdmin()) {
            throw new UnauthorizedException("Você não é membro deste projeto");
        }
        return projectMapper.toResponse(project);
    }

    @Transactional
    @CacheEvict(value = "projects", key = "#user.id")  // Limpa cache ao criar
    public ProjectResponse create(CreateProjectRequest request, User user) {
        if (projectRepository.existsByCode(request.getCode())) {
            throw new BusinessException("Código de projeto '" + request.getCode() + "' já existe");
        }

        var project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .code(request.getCode().toUpperCase())
                .owner(user)
                .build();

        // Dono também é membro
        project.addMember(user);

        var saved = projectRepository.save(project);
        log.info("Projeto criado: {} por {}", saved.getCode(), user.getUsername());
        return projectMapper.toResponse(saved);
    }

    @Transactional
    public ProjectResponse update(Long id, CreateProjectRequest request, User user) {
        var project = findProjectOrThrow(id);

        if (!project.getOwner().equals(user) && !user.isAdmin()) {
            throw new UnauthorizedException("Apenas o dono pode editar o projeto");
        }

        project.setName(request.getName());
        project.setDescription(request.getDescription());

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Transactional
    // @PreAuthorize: segurança no nível do método - verificação antes da execução
    @PreAuthorize("hasRole('ADMIN') or @projectService.isOwner(#id, #user)")
    public void delete(Long id, User user) {
        var project = findProjectOrThrow(id);
        project.setActive(false);  // Soft delete
        projectRepository.save(project);
        log.info("Projeto desativado: {}", project.getCode());
    }

    @Transactional
    public ProjectResponse addMember(Long projectId, Long userId, User requester) {
        var project = findProjectOrThrow(projectId);

        if (!project.getOwner().equals(requester) && !requester.isAdmin()) {
            throw new UnauthorizedException("Apenas o dono pode adicionar membros");
        }

        var newMember = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", userId));

        if (project.isMember(newMember)) {
            throw new BusinessException("Usuário já é membro do projeto");
        }

        project.addMember(newMember);
        return projectMapper.toResponse(projectRepository.save(project));
    }

    // Método auxiliar para @PreAuthorize (SpEL)
    public boolean isOwner(Long projectId, User user) {
        return projectRepository.findById(projectId)
                .map(p -> p.getOwner().equals(user))
                .orElse(false);
    }

    // Método privado reutilizado - DRY principle
    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto", id));
    }
}
