package com.example.RateLimiter.rateLimiter.Models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@Setter
public class Token {
    private long tokenCount;
    private LocalDateTime lastRefresh;
}
