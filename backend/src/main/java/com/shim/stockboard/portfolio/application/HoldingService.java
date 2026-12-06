package com.shim.stockboard.portfolio.application;

import com.shim.stockboard.portfolio.domain.Holding;
import com.shim.stockboard.portfolio.domain.HoldingRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class HoldingService {

    private final HoldingRepository holdingRepository;

    public HoldingService(HoldingRepository holdingRepository) {
        this.holdingRepository = holdingRepository;
    }

    public List<Holding> findAll() {
        return holdingRepository.findAllByOrderByAssetTypeAscSymbolAsc();
    }

    public Holding findById(Long id) {
        return holdingRepository.findById(id)
                .orElseThrow(() -> new HoldingNotFoundException(id));
    }

    @Transactional
    public Holding create(HoldingCommands.Create command) {
        String symbol = Holding.normalizeSymbol(command.symbol());
        if (holdingRepository.existsByAssetTypeAndSymbol(command.assetType(), symbol)) {
            throw new DuplicateHoldingException(command.assetType(), symbol);
        }
        Holding holding = Holding.create(command.assetType(), symbol, command.name(),
                command.quantity(), command.averagePrice());
        try {
            // 사전 검사와 INSERT 사이에 같은 종목이 들어오면 DB 유니크 제약이 최종 방어선
            return holdingRepository.saveAndFlush(holding);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateHoldingException(command.assetType(), symbol);
        }
    }

    @Transactional
    public Holding update(Long id, HoldingCommands.Update command) {
        Holding holding = findById(id);
        holding.rename(command.name());
        holding.changePosition(command.quantity(), command.averagePrice());
        return holding; // 변경 감지(dirty checking)로 트랜잭션 종료 시 UPDATE
    }

    @Transactional
    public void delete(Long id) {
        Holding holding = findById(id);
        holdingRepository.delete(holding);
    }
}
