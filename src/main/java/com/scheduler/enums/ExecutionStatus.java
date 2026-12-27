package com.scheduler.enums;

public enum ExecutionStatus {
    PENDING,
    RUNNING,
    SUCCESS,
    FAILED,
    TIMED_OUT,
    RETRYING,
    DEAD_LETTER
}
