package com.taskflow.controller.web;

import com.taskflow.domain.entity.User;
import com.taskflow.domain.enums.TaskPriority;
import com.taskflow.domain.enums.TaskStatus;
import com.taskflow.dto.request.CreateTaskRequest;
import com.taskflow.service.ProjectService;
import com.taskflow.service.TaskService;
import com.taskflow.domain.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskWebController {

    private final TaskService taskService;
    private final ProjectService projectService;
    private final UserRepository userRepository;

    @GetMapping("/new")
    public String newTaskForm(@RequestParam Long projectId,
                               @AuthenticationPrincipal User currentUser,
                               Model model) {
        var project = projectService.findById(projectId, currentUser);
        var task = new CreateTaskRequest();
        task.setProjectId(projectId);

        model.addAttribute("task", task);
        model.addAttribute("project", project);
        model.addAttribute("priorities", TaskPriority.values());
        model.addAttribute("users", userRepository.findAllActive());
        return "tasks/form";
    }

    @PostMapping("/new")
    public String createTask(@Valid @ModelAttribute("task") CreateTaskRequest request,
                              BindingResult result,
                              @AuthenticationPrincipal User currentUser,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (result.hasErrors()) {
            var project = projectService.findById(request.getProjectId(), currentUser);
            model.addAttribute("project", project);
            model.addAttribute("priorities", TaskPriority.values());
            model.addAttribute("users", userRepository.findAllActive());
            return "tasks/form";
        }

        var created = taskService.create(request, currentUser);
        redirectAttributes.addFlashAttribute("successMessage",
                "Tarefa " + created.taskKey() + " criada com sucesso!");
        return "redirect:/projects/" + request.getProjectId();
    }

    @GetMapping("/{id}")
    public String taskDetail(@PathVariable Long id,
                              @AuthenticationPrincipal User currentUser,
                              Model model) {
        var task = taskService.findById(id, currentUser);
        model.addAttribute("task", task);
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("users", userRepository.findAllActive());
        return "tasks/detail";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                                @RequestParam TaskStatus newStatus,
                                @AuthenticationPrincipal User currentUser,
                                RedirectAttributes redirectAttributes) {
        var task = taskService.updateStatus(id, newStatus, currentUser);
        redirectAttributes.addFlashAttribute("successMessage",
                "Status atualizado para: " + task.statusDisplay());
        return "redirect:/tasks/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteTask(@PathVariable Long id,
                              @RequestParam Long projectId,
                              @AuthenticationPrincipal User currentUser,
                              RedirectAttributes redirectAttributes) {
        taskService.delete(id, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Tarefa removida.");
        return "redirect:/projects/" + projectId;
    }
}
