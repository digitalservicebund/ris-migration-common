package de.bund.digitalservice.ris.migration.common.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import de.bund.digitalservice.ris.migration.common.config.MigrationType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.scope.context.StepContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.test.MetaDataInstanceFactory;

class PublishTaskletTest {

  @Test
  @DisplayName(
      "When executing, given a daily migration, then the output is uploaded without reconciliation and the daily exit status is set")
  void execute_dailyMigration_uploadsAndSetsDailyExitStatus() throws Exception {
    var s3MigrationService = mock(S3MigrationService.class);
    var tasklet = new PublishTasklet(s3MigrationService, "/output");
    StepExecution stepExecution =
        MetaDataInstanceFactory.createStepExecution(
            new JobParametersBuilder()
                .addString("migrationType", MigrationType.DAILY.name())
                .toJobParameters());
    StepContribution stepContribution = new StepContribution(stepExecution);
    ChunkContext chunkContext = new ChunkContext(new StepContext(stepExecution));

    RepeatStatus result = tasklet.execute(stepContribution, chunkContext);

    verify(s3MigrationService).uploadFolder("/output", MigrationType.DAILY);
    verify(s3MigrationService, never()).reconcileDestination(any());
    assertThat(stepContribution.getExitStatus())
        .isEqualTo(new ExitStatus(PublishTasklet.DAILY_MIGRATION_COMPLETED));
    assertThat(result).isEqualTo(RepeatStatus.FINISHED);
  }

  @Test
  @DisplayName(
      "When executing, given a monthly migration, then the output is uploaded and reconciled and the monthly exit status is set")
  void execute_monthlyMigration_uploadsAndSetsMonthlyExitStatus() throws Exception {
    var s3MigrationService = mock(S3MigrationService.class);
    var tasklet = new PublishTasklet(s3MigrationService, "/output");
    StepExecution stepExecution =
        MetaDataInstanceFactory.createStepExecution(
            new JobParametersBuilder()
                .addString("migrationType", MigrationType.MONTHLY.name())
                .toJobParameters());
    StepContribution stepContribution = new StepContribution(stepExecution);
    ChunkContext chunkContext = new ChunkContext(new StepContext(stepExecution));

    tasklet.execute(stepContribution, chunkContext);

    verify(s3MigrationService).uploadFolder("/output", MigrationType.MONTHLY);
    verify(s3MigrationService).reconcileDestination(any());
    assertThat(stepContribution.getExitStatus())
        .isEqualTo(new ExitStatus(PublishTasklet.MONTHLY_MIGRATION_COMPLETED));
  }

  @Test
  @DisplayName(
      "When executing, given no S3 service, then the upload is skipped but the exit status is still set")
  void execute_nullS3Service_skipsUploadButStillSetsExitStatus() throws Exception {
    var tasklet = new PublishTasklet(null, "/output");
    StepExecution stepExecution =
        MetaDataInstanceFactory.createStepExecution(
            new JobParametersBuilder()
                .addString("migrationType", MigrationType.DAILY.name())
                .toJobParameters());
    StepContribution stepContribution = new StepContribution(stepExecution);
    ChunkContext chunkContext = new ChunkContext(new StepContext(stepExecution));

    RepeatStatus result = tasklet.execute(stepContribution, chunkContext);

    assertThat(stepContribution.getExitStatus())
        .isEqualTo(new ExitStatus(PublishTasklet.DAILY_MIGRATION_COMPLETED));
    assertThat(result).isEqualTo(RepeatStatus.FINISHED);
  }
}
