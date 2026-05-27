package com.course.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AccountStatusResponse {
    private boolean exists;
    private boolean active;
}