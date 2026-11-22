package com.bloodlink.inventory.config;

import com.bloodlink.inventory.domain.BloodGroup;
import com.bloodlink.inventory.domain.BloodUnit;
import com.bloodlink.inventory.domain.ComponentType;
import com.bloodlink.inventory.repository.BloodUnitRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Seeds a few units on first start so the demo has data. */
@Component
@ConditionalOnProperty(name = "bloodlink.inventory.seed-sample-data", havingValue = "true")
public class SampleDataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleDataLoader.class);

    private final BloodUnitRepository repository;

    public SampleDataLoader(BloodUnitRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();
        List<BloodUnit> units = List.of(
                unit("BU-0001", BloodGroup.O_NEG, ComponentType.RED_CELLS, today.minusDays(3), 42, true),
                unit("BU-0002", BloodGroup.O_NEG, ComponentType.RED_CELLS, today.minusDays(2), 42, true),
                unit("BU-0003", BloodGroup.O_NEG, ComponentType.RED_CELLS, today.minusDays(1), 42, null),
                unit("BU-0004", BloodGroup.A_POS, ComponentType.RED_CELLS, today.minusDays(5), 42, true),
                unit("BU-0005", BloodGroup.A_POS, ComponentType.PLASMA, today.minusDays(4), 365, true),
                unit("BU-0006", BloodGroup.B_POS, ComponentType.PLATELETS, today.minusDays(2), 5, true),
                unit("BU-0007", BloodGroup.B_POS, ComponentType.PLATELETS, today, 5, null),
                unit("BU-0008", BloodGroup.AB_NEG, ComponentType.WHOLE_BLOOD, today.minusDays(6), 35, false),
                unit("BU-0009", BloodGroup.O_POS, ComponentType.WHOLE_BLOOD, today.minusDays(1), 35, true),
                unit("BU-0010", BloodGroup.O_POS, ComponentType.RED_CELLS, today.minusDays(1), 42, null)
        );
        repository.saveAll(units);
        log.info("Seeded {} sample blood units", units.size());
    }

    /** screeningPassed: true = AVAILABLE, false = DISCARDED, null = still AWAITING_SCREENING. */
    private static BloodUnit unit(String code, BloodGroup group, ComponentType component,
                                  LocalDate collected, int shelfLifeDays, Boolean screeningPassed) {
        int volume = switch (component) {
            case WHOLE_BLOOD -> 450;
            case RED_CELLS -> 280;
            case PLASMA -> 250;
            case PLATELETS -> 50;
        };
        BloodUnit unit = new BloodUnit(code, group, component, volume, collected,
                collected.plusDays(shelfLifeDays), "Fridge-" + component.name().charAt(0));
        if (screeningPassed != null) {
            unit.recordScreeningResult(screeningPassed);
        }
        return unit;
    }
}
