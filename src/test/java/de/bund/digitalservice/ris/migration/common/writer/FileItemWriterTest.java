package de.bund.digitalservice.ris.migration.common.writer;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ExecutionContext;

class FileItemWriterTest {

  record TestItem(String number, String content) implements MigrationOutputItem {
    @Override
    public String getDocumentNumber() {
      return number;
    }

    @Override
    public String getXmlContent() {
      return content;
    }
  }

  @Test
  @DisplayName(
      "When opening the writer, given a nested output directory that does not exist, then the directory is created")
  void open_createsOutputDirectory(@TempDir Path base) throws Exception {
    Path outDir = base.resolve("output/nested");
    var writer = new FileItemWriter<TestItem>(outDir.toString(), ".xml");

    writer.open(new ExecutionContext());

    assertThat(Files.exists(outDir)).isTrue();
  }

  @Test
  @DisplayName("When writing, given an item, then a file with its content is created")
  void write_createsFileWithContent(@TempDir Path outDir) throws Exception {
    var writer = new FileItemWriter<TestItem>(outDir.toString(), ".xml");
    writer.open(new ExecutionContext());

    writer.write(new Chunk<>(List.of(new TestItem("DOC001", "<akn>content</akn>"))));

    Path file = outDir.resolve("DOC001/DOC001.xml");
    assertThat(Files.exists(file)).isTrue();
    assertThat(Files.readString(file)).isEqualTo("<akn>content</akn>");
  }

  @Test
  @DisplayName("When writing, given a filter, then rejected items are not written")
  void write_withFilter_skipsRejectedItems(@TempDir Path outDir) throws Exception {
    var writer =
        new FileItemWriter<TestItem>(
            outDir.toString(), ".xml", item -> !item.number().startsWith("SKIP"));
    writer.open(new ExecutionContext());

    writer.write(
        new Chunk<>(List.of(new TestItem("OK001", "content"), new TestItem("SKIP002", "skip"))));

    assertThat(Files.exists(outDir.resolve("OK001/OK001.xml"))).isTrue();
    assertThat(Files.exists(outDir.resolve("SKIP002/SKIP002.xml"))).isFalse();
  }

  @Test
  @DisplayName(
      "When writing to output, given an item and the XML extension, then an XML file is written")
  void writeToOutput_staticMethod_writesXmlFile(@TempDir Path outDir) throws Exception {
    FileItemWriter.writeToOutput(new TestItem("STATIC", "<data/>"), outDir.toString(), ".xml");

    Path file = outDir.resolve("STATIC/STATIC.xml");
    assertThat(Files.exists(file)).isTrue();
    assertThat(Files.readString(file)).isEqualTo("<data/>");
  }

  @Test
  @DisplayName(
      "When writing to output, given an item and an HTML content extractor, then an HTML file is written")
  void writeToOutput_staticMethod_writesHtmlFile(@TempDir Path outDir) throws Exception {
    Function<TestItem, String> htmlExtractor =
        item -> String.format("<div>%s</div>", item.getXmlContent());
    FileItemWriter.writeToOutput(
        new TestItem("HTML", "<data/>"), outDir.toString(), ".html", htmlExtractor);

    Path file = outDir.resolve("HTML/HTML.html");
    assertThat(Files.exists(file)).isTrue();
    assertThat(Files.readString(file)).isEqualTo("<div><data/></div>");
  }

  @Test
  @DisplayName(
      "When writing to output, given an output directory that does not exist yet, then it is created and the file is written")
  void writeToOutput_staticMethod_outputDirectoryDoesNotExistYet_createsItAndWritesFile(
      @TempDir Path base) throws Exception {
    Path outDir = base.resolve("not-yet-created");

    FileItemWriter.writeToOutput(new TestItem("STATIC", "<data/>"), outDir.toString(), ".xml");

    Path file = outDir.resolve("STATIC/STATIC.xml");
    assertThat(Files.exists(file)).isTrue();
    assertThat(Files.readString(file)).isEqualTo("<data/>");
  }

  @Test
  @DisplayName(
      "When writing to output, given a document number and extension, then the file is written at the relative path")
  void writeToOutput_writesFileAtRelativePath(@TempDir Path outDir) {
    FileItemWriter.writeToOutput(new TestItem("DOC001", "<data/>"), outDir.toString(), ".akn.xml");

    assertThat(FileItemWriter.relativePath("DOC001", ".akn.xml"))
        .isEqualTo("DOC001/DOC001.akn.xml");
    assertThat(outDir.resolve(FileItemWriter.relativePath("DOC001", ".akn.xml")))
        .isRegularFile()
        .hasContent("<data/>");
  }

  @Test
  @DisplayName("When writing, given an empty chunk, then nothing is written")
  void write_emptyChunk_writesNothing(@TempDir Path outDir) throws Exception {
    var writer = new FileItemWriter<TestItem>(outDir.toString(), ".xml");
    writer.open(new ExecutionContext());

    writer.write(new Chunk<>(List.of()));

    assertThat(Files.list(outDir).count()).isZero();
  }
}
