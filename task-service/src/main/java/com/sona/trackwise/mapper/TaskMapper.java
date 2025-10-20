package com.sona.trackwise.mapper;

import com.sona.trackwise.dto.TaskRequest;
import com.sona.trackwise.dto.TaskResponse;
import com.sona.trackwise.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

import com.sona.trackwise.dto.TaskResponse;
import com.sona.trackwise.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface TaskMapper {
    TaskMapper INSTANCE = Mappers.getMapper(TaskMapper.class);

    @Mapping(target = "id", ignore = true)
    Task mapTaskRequestToTaskEntity(TaskRequest taskRequest);
    List<TaskResponse> tasksEntityToTaskResponses(List<Task> tasks);
}