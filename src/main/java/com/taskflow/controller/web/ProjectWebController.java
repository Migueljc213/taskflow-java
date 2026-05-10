package com.taskflow.controller.web;

import com.taskflow.domain.entity.User;
import com.taskflow.domain.enums.TaskPriority;
import com.taskflow.domain.enums.TaskStatus;
import com.taskflow.dto.request.CreateProjectRequest;
import com.taskflow.service.ProjectService;
import com.taskflow.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectWebController {

    private final ProjectService projectService;
    private final TaskService taskService;

    @GetMapping
    public String listProjects(@AuthenticationPrincipal User currentUser, Model model) {
        model.addAttribute("projects", projectService.findAllByUser(currentUser));
        return "projects/list";
    }

    @GetMapping("/new")
    public String newProjectForm(Model model) {
        model.addAttribute("project", new CreateProjectRequest());
        return "projects/form";
    }

    @PostMapping("/new")
    public String createProject(
            @Valid @ModelAttribute("project") CreateProjectRequest request,
            BindingResult result,
            @AuthenticationPrincipal User currentUser,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "projects/form";
        }

        try {
            var created = projectService.create(request, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Projeto " + created.code() + " criado com sucesso!");
            return "redirect:/projects";
        } catch (Exception e) {
            result.rejectValue("code", "error.code", e.getMessage());
            return "projects/form";
        }
    }

    @GetMapping("/{id}")
    public String projectDetail(@PathVariable Long id,
                                 @RequestParam(required = false) TaskStatus statusFilter,
                                 @AuthenticationPrincipal User currentUser,
                                 Model model) {
        var project = projectService.findById(id, currentUser);
        var tasks = taskService.findByProject(id, currentUser);

        model.addAttribute("project", project);
        model.addAttribute("tasks", tasks);
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("priorities", TaskPriority.values());
        model.addAttribute("statusFilter", statusFilter);
        return "projects/detail";
    }

    @GetMapping("/{id}/edit")
    public String editProjectForm(@PathVariable Long id,
                                   @AuthenticationPrincipal User currentUser,
                                   Model model) {
        var project = projectService.findById(id, currentUser);
        var request = new CreateProjectRequest(project.name(), project.description(), project.code());
        model.addAttribute("project", request);
        model.addAttribute("projectId", id);
        return "projects/form";
    }

    @PostMapping("/{id}/edit")
    public String updateProject(@PathVariable Long id,
                                 @Valid @ModelAttribute("project") CreateProjectRequest request,
                                 BindingResult result,
                                 @AuthenticationPrincipal User currentUser,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "projects/form";
        }

        projectService.update(id, request, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Projeto atualizado com sucesso!");
        return "redirect:/projects/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteProject(@PathVariable Long id,
                                 @AuthenticationPrincipal User currentUser,
                                 RedirectAttributes redirectAttributes) {
        projectService.delete(id, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Projeto removido.");
        return "redirect:/projects";
    }
}
