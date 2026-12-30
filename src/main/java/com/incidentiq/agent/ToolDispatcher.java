package com.incidentiq.agent;

@FunctionalInterface
public interface ToolDispatcher {

    String execute(String toolName);
}
