package com.minehaul.contract.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.math.BigDecimal;

@Getter
public class ContractAcceptedEvent extends ApplicationEvent {

    private final String jobId;
    private final String haulerId;
    private final String minerId;
    private final BigDecimal amountGhes;

    public ContractAcceptedEvent(Object source, String jobId, String haulerId, String minerId, BigDecimal amountGhes) {
        super(source);
        this.jobId = jobId;
        this.haulerId = haulerId;
        this.minerId = minerId;
        this.amountGhes = amountGhes;
    }
}

