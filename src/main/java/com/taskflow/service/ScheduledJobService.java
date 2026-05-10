package com.taskflow.service;

import com.taskflow.domain.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


// Demonstra @Scheduled: jobs periódicos sem frameworks externos
@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledJobService {

    private final TaskRepository taskRepository;

    // Executa todo dia às 8h - expressão cron: segundo minuto hora dia mês diaSemana
    @Scheduled(cron = "0 0 8 * * *")
    @Transactional(readOnly = true)
    public void logOverdueTasksReport() {
        long count = taskRepository.count();
        log.info("[SCHEDULER] Relatório diário: {} tarefas cadastradas no sistema", count);
    }

    // Executa a cada 30 minutos (fixedRate em ms)
    @Scheduled(fixedRate = 1_800_000)
    public void cleanupCache() {
        log.debug("[SCHEDULER] Verificação periódica de cache executada");
    }
}
