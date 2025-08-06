package com.pinai.rcs.event.eneity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Data
@AllArgsConstructor
public class TaskAssignEntity {

    private String taskId;

    private String vehicleId;

}
