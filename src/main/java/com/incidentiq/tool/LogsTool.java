package com.incidentiq.tool;

import com.incidentiq.LogLevel;
import com.incidentiq.model.LogsDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LogsTool {
    public List<LogsDto> getLogs(ToolArguments arguments) {
        return List.of(new LogsDto("HikariPool connection timeout", LogLevel.ERROR));
    }
}
