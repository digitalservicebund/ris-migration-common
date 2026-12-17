package de.bund.digitalservice.ris.migration.common.service;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import de.bund.digitalservice.ris.migration.common.config.MigrationType;
import java.time.LocalDate;
import java.time.Month;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.infrastructure.item.ExecutionContext;

@ExtendWith(MockitoExtension.class)
class MigrationStatusServiceTest {

  @Mock private MigrationStatusUpdater updater;

  private MigrationStatusService service;

  @BeforeEach
  void setUp() {
    service = new MigrationStatusService(updater);
  }

  @Test
  @DisplayName(
      "When updating the status, given a daily migration with a new daily version, then the daily version is updated")
  void updateStatus_daily_delegatesToUpdaterWithDailyVersion() {
    var context = new ExecutionContext();
    context.put("newDailyVersion", LocalDate.of(2025, Month.JANUARY, 15));

    service.updateStatus(context, MigrationType.DAILY);

    verify(updater).updateDaily(LocalDate.of(2025, Month.JANUARY, 15));
    verify(updater, never()).updateHistoricAndDaily(org.mockito.ArgumentMatchers.any());
  }

  @Test
  @DisplayName(
      "When updating the status, given a monthly migration with a new historic version, then the historic and daily versions are updated")
  void updateStatus_monthly_delegatesToUpdaterWithHistoricVersion() {
    var context = new ExecutionContext();
    context.put("newHistoricVersion", LocalDate.of(2024, Month.DECEMBER, 26));

    service.updateStatus(context, MigrationType.MONTHLY);

    verify(updater).updateHistoricAndDaily(LocalDate.of(2024, Month.DECEMBER, 26));
    verify(updater, never()).updateDaily(org.mockito.ArgumentMatchers.any());
  }

  @Test
  @DisplayName("When updating the status, given no version in the context, then no update happens")
  void updateStatus_noContextKeys_skipsUpdate() {
    service.updateStatus(new ExecutionContext(), MigrationType.DAILY);

    verify(updater, never()).updateDaily(org.mockito.ArgumentMatchers.any());
    verify(updater, never()).updateHistoricAndDaily(org.mockito.ArgumentMatchers.any());
  }

  @Test
  @DisplayName(
      "When updating the status, given a monthly migration with only a daily version, then no update happens")
  void updateStatus_monthlyMigrationType_dailyVersionKeyPresent_ignoresDailyKey() {
    // "newDailyVersion" is only honored when migrationType is "daily" (see
    // updateStatus_daily_delegatesToUpdaterWithDailyVersion); a monthly run with no historic key
    // present must skip the update even if a stray daily key exists in the context.
    var context = new ExecutionContext();
    context.put("newDailyVersion", LocalDate.of(2025, Month.JANUARY, 15));

    service.updateStatus(context, MigrationType.MONTHLY);

    verify(updater, never()).updateDaily(org.mockito.ArgumentMatchers.any());
    verify(updater, never()).updateHistoricAndDaily(org.mockito.ArgumentMatchers.any());
  }
}
