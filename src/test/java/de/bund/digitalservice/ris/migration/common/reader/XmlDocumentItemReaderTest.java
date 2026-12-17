package de.bund.digitalservice.ris.migration.common.reader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import de.bund.digitalservice.ris.migration.common.model.JurisDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.ParseException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;

class XmlDocumentItemReaderTest {

  private XmlDocumentItemReader reader;

  @BeforeEach
  void setUp() {
    reader = new XmlDocumentItemReader();
  }

  @Test
  @DisplayName("When reading, given an XML file, then the parsed document is returned")
  void read_xmlFile_returnsParsedDocument() {
    reader.setResource(new ClassPathResource("test-document.xml"));

    JurisDocument result = reader.read();

    assertThat(result).isNotNull();
    assertThat(result.document()).isNotNull();
    assertThat(result.content()).contains("<root>");
    assertThat(result.filename()).endsWith("test-document.xml");
  }

  @Test
  @DisplayName(
      "When reading, given a JSON file, then the content is returned without a parsed document")
  void read_jsonFile_returnsNullDocument() {
    reader.setResource(new ClassPathResource("test-document.json"));

    JurisDocument result = reader.read();

    assertThat(result).isNotNull();
    assertThat(result.document()).isNull();
    assertThat(result.content()).contains("\"test\"");
  }

  @Test
  @DisplayName("When reading twice, given the same resource, then the second read returns null")
  void read_calledTwiceOnSameResource_secondCallReturnsNull() {
    reader.setResource(new ClassPathResource("test-document.xml"));

    reader.read();
    JurisDocument second = reader.read();

    assertThat(second).isNull();
  }

  @Test
  @DisplayName("When reading, given no resource has been set, then null is returned")
  void read_noResourceSet_returnsNull() {
    JurisDocument result = reader.read();
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("When reading, given invalid XML, then a parse exception is thrown")
  void read_invalidXml_throwsParseException() {
    var badXml =
        new ByteArrayResource("<unclosed>".getBytes()) {
          @Override
          public String getFilename() {
            return "bad.xml";
          }
        };
    reader.setResource(badXml);

    assertThatThrownBy(reader::read).isInstanceOf(ParseException.class);
  }

  @Test
  @DisplayName(
      "When setting a resource, given a resource has already been read, then the read state is reset")
  void setResource_resetsReadState() {
    reader.setResource(new ClassPathResource("test-document.xml"));
    reader.read();

    reader.setResource(new ClassPathResource("test-document.xml"));
    JurisDocument result = reader.read();

    assertThat(result).isNotNull();
  }
}
