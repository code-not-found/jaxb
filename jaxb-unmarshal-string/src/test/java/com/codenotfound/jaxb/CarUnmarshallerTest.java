package com.codenotfound.jaxb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.StringReader;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.xml.sax.SAXParseException;

import com.codenotfound.jaxb.model.Car;

import jakarta.xml.bind.JAXB;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.UnmarshalException;

class CarUnmarshallerTest {

  private static final String XML = """
      <?xml version="1.0" encoding="UTF-8"?>
      <car id="ABC-123">
        <make>Passat</make>
        <manufacturer>Volkswagen</manufacturer>
      </car>
      """;

  private CarUnmarshaller carUnmarshaller;

  @BeforeEach
  void setUp() throws JAXBException {
    carUnmarshaller = new CarUnmarshaller();
  }

  @Test
  void unmarshal() throws JAXBException {
    Car car = carUnmarshaller.unmarshal(XML);

    assertThat(car.getId()).isEqualTo("ABC-123");
    assertThat(car.getMake()).isEqualTo("Passat");
    assertThat(car.getManufacturer()).isEqualTo("Volkswagen");
  }

  @Test
  void unmarshalWithTheJaxbHelperClass() {
    Car car = JAXB.unmarshal(new StringReader(XML), Car.class);

    assertThat(car.getMake()).isEqualTo("Passat");
  }

  @Test
  void unmarshalAnUnknownRootElement() {
    String xml = "<truck id=\"DEF-456\"><make>Actros</make></truck>";

    assertThatThrownBy(() -> carUnmarshaller.unmarshal(xml))
        .isInstanceOf(UnmarshalException.class)
        .hasMessageContaining("unexpected element (uri:\"\", local:\"truck\")");
  }

  @Test
  void unmarshalMalformedXml() {
    String xml = "<car id=\"ABC-123\"><make>Passat</car>";

    assertThatThrownBy(() -> carUnmarshaller.unmarshal(xml))
        .isInstanceOf(UnmarshalException.class)
        .cause()
        .isInstanceOf(SAXParseException.class)
        .hasMessageContaining("</make>");
  }
}
