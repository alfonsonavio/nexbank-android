package com.alfonsonavio.nexbank.core.domain.usecase

import com.alfonsonavio.nexbank.core.model.Account
import com.alfonsonavio.nexbank.core.model.NewTransfer

/**
 * Checks a transfer against its source account befoire sending it.
 *
 * Returns every problem fund, so the form can show them all at once; an empty  set means
 * the transfer can be sent. The backend validates again; this is early feedback, not
 * final word.
 */
class ValidateTransferUseCase {
    operator fun invoke(source: Account, transfer: NewTransfer): Set<TransferValidationError> {
        require(source.id == transfer.sourceAccountId) { "Source account does not match the transfer" }

        return buildSet {
            if (!source.canSendMoney) {
                add(TransferValidationError.SOURCE_ACCOUNT_NOT_OPERATIONAL)
            }
            if (transfer.destinationIban == source.iban) {
                add(TransferValidationError.SAME_ACCOUNT)
            }
            if (transfer.amount.currency != source.currency) {
                add(TransferValidationError.CURRENCY_MISMATCH)
            } else if (transfer.amount > source.availableBalance) {
                add(TransferValidationError.INSUFFICIENT_FUNDS)
            }
        }
    }
}
