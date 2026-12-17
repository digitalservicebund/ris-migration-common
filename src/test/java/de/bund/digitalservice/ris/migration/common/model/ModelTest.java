package de.bund.digitalservice.ris.migration.common.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ModelTest {

  @Test
  @DisplayName(
      "When creating a document number reference, given a document number, then the accessor returns it")
  void documentNumberReference_recordAccessor() {
    var ref = DocumentNumberReference.of("DOC001");
    assertThat(ref.documentNumber()).isEqualTo("DOC001");
  }

  @Test
  @DisplayName(
      "When creating a juris document, given filename, content and no document, then the accessors return these values")
  void jurisDocument_recordAccessors() {
    var doc = new JurisDocument("file.xml", "<root/>", null);
    assertThat(doc.filename()).isEqualTo("file.xml");
    assertThat(doc.content()).isEqualTo("<root/>");
    assertThat(doc.document()).isNull();
  }

  @Test
  @DisplayName(
      "When listing the migration status values, given the enum, then all statuses are returned in order")
  void migrationStatus_values() {
    assertThat(MigrationStatus.values())
        .containsExactly(
            MigrationStatus.READ_SUCCEEDED,
            MigrationStatus.READ_FAILED,
            MigrationStatus.TRANSFORMATION_SUCCEEDED,
            MigrationStatus.TRANSFORMATION_FAILED,
            MigrationStatus.VALIDATION_FAILED);
  }

  @Test
  @DisplayName(
      "When listing the migration error type values, given the enum, then error and warning are returned in order")
  void migrationErrorType_values() {
    assertThat(MigrationErrorType.values())
        .containsExactly(MigrationErrorType.ERROR, MigrationErrorType.WARNING);
  }
}
