package de.bund.digitalservice.ris.migration.common.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChangeLogServiceTest {

  private ChangeLogService service;

  @BeforeEach
  void setUp() {
    service = new ChangeLogService();
  }

  @Test
  @DisplayName(
      "When building the changelog, given changed and deleted files, then both are included")
  void buildChangeLog_includesChangedAndDeleted() {
    service.addChanged("doc1.xml");
    service.addDeleted("doc2.xml");

    String result = service.buildChangeLog();

    assertThat(result)
        .contains("\"changed\"")
        .contains("doc1.xml")
        .contains("\"deleted\"")
        .contains("doc2.xml");
  }

  @Test
  @DisplayName(
      "When building the changelog, given a file both changed and deleted, then it is only included as deleted")
  void buildChangeLog_filenameInBothChangedAndDeleted_onlyIncludedInDeleted() {
    service.addChanged("doc1.xml");
    service.addDeleted("doc1.xml");

    String result = service.buildChangeLog();

    assertThat(result).contains("\"changed\":[]").contains("\"deleted\":[\"doc1.xml\"]");
  }

  @Test
  @DisplayName("When building the changelog, given a previous build, then the lists are empty")
  void buildChangeLog_clearsListsAfterBuild() {
    service.addChanged("doc1.xml");
    service.buildChangeLog();

    String second = service.buildChangeLog();

    assertThat(second).contains("\"changed\":[]").contains("\"deleted\":[]");
  }

  @Test
  @DisplayName(
      "When building the full changelog, given changed and deleted files, then only the change all flag is returned")
  void buildChangeLogAll_returnsChangeAllFlag() {
    service.addChanged("doc1.xml");
    service.addDeleted("doc2.xml");

    String result = service.buildChangeLogAll();

    assertThat(result).isEqualTo("{\"change_all\":true}");
  }

  @Test
  @DisplayName("When building the full changelog, given changed files, then the lists are cleared")
  void buildChangeLogAll_clearsLists() {
    service.addChanged("doc1.xml");
    service.buildChangeLogAll();

    String result = service.buildChangeLog();

    assertThat(result).contains("\"changed\":[]");
  }
}
