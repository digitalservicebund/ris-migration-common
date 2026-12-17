package de.bund.digitalservice.ris.migration.common.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.Month;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@ExtendWith(OutputCaptureExtension.class)
class PrintTimeUsedStepListenerTest {

  @Test
  @DisplayName("When the step has finished, given a step execution, then null is returned")
  void afterStep_returnsNull() {
    var listener = new PrintTimeUsedStepListener();
    var stepExecution = mock(StepExecution.class);
    when(stepExecution.getCreateTime())
        .thenReturn(LocalDateTime.of(2025, Month.JANUARY, 15, 10, 0, 0));
    when(stepExecution.getEndTime())
        .thenReturn(LocalDateTime.of(2025, Month.JANUARY, 15, 10, 5, 30));

    var result = listener.afterStep(stepExecution);

    assertThat(result).isNull();
  }

  @Test
  @DisplayName(
      "When the step has finished, given a duration of zero, then no exception is thrown and null is returned")
  void afterStep_zeroDuration_doesNotThrow() {
    var listener = new PrintTimeUsedStepListener();
    var stepExecution = mock(StepExecution.class);
    var now = LocalDateTime.of(2025, Month.JANUARY, 15, 10, 0, 0);
    when(stepExecution.getCreateTime()).thenReturn(now);
    when(stepExecution.getEndTime()).thenReturn(now);

    var result = listener.afterStep(stepExecution);
    assertThat(result).isNull();
  }

  @Test
  @DisplayName(
      "When a step starts, given a step name, then a start banner with the step name is logged")
  void beforeStep(CapturedOutput output) {
    var listener = new PrintTimeUsedStepListener();
    var stepExecution = mock(StepExecution.class);
    when(stepExecution.getStepName()).thenReturn("processXmlFilesStep");

    listener.beforeStep(stepExecution);

    assertThat(output.getOut())
        .containsSubsequence(
            "######### STEP START #########",
            "processXmlFilesStep",
            "##############################");
  }
}
