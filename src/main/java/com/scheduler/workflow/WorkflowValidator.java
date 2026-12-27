package com.scheduler.workflow;

import com.scheduler.dto.WorkflowRequest;
import com.scheduler.exception.WorkflowException;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class WorkflowValidator {

    public void validate(WorkflowRequest request) {
        if (request == null || request.getTasks() == null || request.getTasks().isEmpty()) {
            throw new WorkflowException("Workflow must contain at least one task");
        }

        Set<String> taskKeys = new HashSet<>();
        Map<String, List<String>> graph = new HashMap<>();

        for (WorkflowRequest.WorkflowTask task : request.getTasks()) {
            if (!taskKeys.add(task.getTaskKey())) {
                throw new WorkflowException("Duplicate taskKey found: " + task.getTaskKey());
            }
            graph.put(task.getTaskKey(), task.getDependsOn() != null ? task.getDependsOn() : Collections.emptyList());
        }

        for (WorkflowRequest.WorkflowTask task : request.getTasks()) {
            if (task.getDependsOn() == null) {
                continue;
            }
            for (String dep : task.getDependsOn()) {
                if (!taskKeys.contains(dep)) {
                    throw new WorkflowException("Task '" + task.getTaskKey() + "' depends on unknown task '" + dep + "'");
                }
                if (dep.equals(task.getTaskKey())) {
                    throw new WorkflowException("Task '" + task.getTaskKey() + "' cannot depend on itself");
                }
            }
        }

        if (hasCycle(graph)) {
            throw new WorkflowException("Workflow DAG contains a cycle");
        }
    }

    private boolean hasCycle(Map<String, List<String>> graph) {
        // 0 = unvisited, 1 = visiting, 2 = visited
        Map<String, Integer> state = new HashMap<>();
        for (String node : graph.keySet()) {
            if (state.getOrDefault(node, 0) == 0) {
                if (dfsCycle(node, graph, state)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean dfsCycle(String node, Map<String, List<String>> graph, Map<String, Integer> state) {
        state.put(node, 1);
        for (String dep : graph.getOrDefault(node, Collections.emptyList())) {
            int depState = state.getOrDefault(dep, 0);
            if (depState == 1) {
                return true;
            }
            if (depState == 0 && dfsCycle(dep, graph, state)) {
                return true;
            }
        }
        state.put(node, 2);
        return false;
    }
}
