package com.yuanscore.common.exception;

public interface ErrorCode {
    int PARAM_ERROR = 400;
    int UNAUTHORIZED = 40100;
    int FORBIDDEN = 40300;
    int NOT_FOUND = 40400;
    int CONFLICT = 40900;
    int FILE_TOO_LARGE = 41300;
    int RATE_LIMITED = 42900;
    int INTERNAL_ERROR = 500;
    int INVALID_SCORE_FORMAT = 40001;
    int INVALID_FILE_TYPE = 40002;
    int DUPLICATE_LIKE = 40901;
}
