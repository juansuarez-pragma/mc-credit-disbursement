package com.stech.mcc_credit_disbursement_service.service.impl;

import com.stech.mcc_credit_disbursement_service.client.IAccountRESTClient;
import com.stech.mcc_credit_disbursement_service.config.PublisherMessageService;
import com.stech.mcc_credit_disbursement_service.dto.AccountDTO;
import com.stech.mcc_credit_disbursement_service.dto.CreditDisbursementDTO;
import com.stech.mcc_credit_disbursement_service.dto.DepositDTO;
import com.stech.mcc_credit_disbursement_service.entity.CreditDisbursementEntity;
import com.stech.mcc_credit_disbursement_service.event.CreditDisbursementEvent;
import com.stech.mcc_credit_disbursement_service.repository.ICreditDisbursementRepository;
import com.stech.mcc_credit_disbursement_service.service.interfaces.ICreditDisbursementService;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Log4j2
@Service
@AllArgsConstructor
public class CreditDisbursementServiceImpl implements ICreditDisbursementService {

    private final ICreditDisbursementRepository creditDisbursementRepository;
    private final IAccountRESTClient accountRESTClient;
    private final PublisherMessageService publisherMessageService;

    @Override
    public List<CreditDisbursementDTO> getAll() {
        return this.creditDisbursementRepository.findAll().stream().map(CreditDisbursementEntity::getDto).toList();
    }

    @Override
    public CreditDisbursementDTO add(CreditDisbursementDTO creditDisbursementDTO) {
        log.info("Add credit disbursement {}", creditDisbursementDTO);
        ResponseEntity<AccountDTO> responseEntityDepositInAccount = this.accountRESTClient.depositInAccount(
                DepositDTO.builder()
                        .accountNumber(creditDisbursementDTO.getAccountNumber())
                        .amount(creditDisbursementDTO.getAmount())
                        .customerCu(creditDisbursementDTO.getCustomerCu())
                        .build()
        );
        if (responseEntityDepositInAccount.getStatusCode().is2xxSuccessful()) {
            log.info("Deposit in account successful");
            CreditDisbursementEntity creditDisbursementEntity = new CreditDisbursementEntity();
            creditDisbursementEntity.setData(creditDisbursementDTO);
            CreditDisbursementEntity saveEntity = this.creditDisbursementRepository.save(creditDisbursementEntity);

            CreditDisbursementEvent creditDisbursementEvent = CreditDisbursementEvent.builder()
                    .accountNumber(creditDisbursementDTO.getAccountNumber())
                    .customerCu(creditDisbursementDTO.getCustomerCu())
                    .amount(creditDisbursementDTO.getAmount())
                    .email("juan.suarez@pragma.com.co")
                    .build();
            this.publisherMessageService.sendCreditDisbursementEvent(creditDisbursementEvent);
            return saveEntity.getDto();
        }
        return CreditDisbursementDTO.builder().build();
    }

    @Override
    public CreditDisbursementDTO update(CreditDisbursementDTO creditDisbursementDTO) {
        return null;
    }

    @Override
    public CreditDisbursementDTO delete(CreditDisbursementDTO creditDisbursementDTO) {
        return null;
    }

    @Override
    public CreditDisbursementDTO getById(String id) {
        return null;
    }
}
