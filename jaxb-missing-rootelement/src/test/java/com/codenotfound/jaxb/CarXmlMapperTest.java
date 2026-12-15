package com.codenotfound.jaxb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.StringReader;
import java.io.StringWriter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.codenotfound.jaxb.model.Car;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.MarshalException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.UnmarshalException;
import jakarta.xml.bind.Unmarshaller;

class CarXmlMapperTest {

  private static final String PASSAT_XML = """
      <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
      <car id="ABC-123">
          <make>Passat</make>
          <manufacturer>Volkswagen</manufacturer>
      </car>
      """;

  private static final String GOLF_XML = """
      <?xml version="1.0" encoding="UTF-8"?>
      <car id="DEF-456">
        <make>Golf</make>
        <manufacturer>Volkswagen</manufacturer>
      </car>
      """;

  private CarXmlMapper carXmlMapper;

  @BeforeEach
  void setUp() throws JAXBException {
    carXmlMapper = new CarXmlMapper();
  }

  @Test
  void marshalWithoutRootElementFails() throws JAXBException {
    Car car = new Car("ABC-123", "Passat", "Volkswagen");
    Marshaller marshaller = JAXBContext.newInstance(Car.class).createMarshaller();

    assertThatThrownBy(() -> marshaller.marshal(car, new StringWriter()))
        .isInstanceOf(MarshalException.class)
        .cause()
        .hasMessageContaining("is missing an @XmlRootElement annotation");
  }

  @Test
  void marshal() throws JAXBException {
    Car car = new Car("ABC-123", "Passat", "Volkswagen");

    assertThat(carXmlMapper.marshal(car)).isEqualTo(PASSAT_XML);
  }

  @Test
  void unmarshalWithoutRootElementFails() throws JAXBException {
    Unmarshaller unmarshaller = JAXBContext.newInstance(Car.class).createUnmarshaller();

    assertThatThrownBy(() -> unmarshaller.unmarshal(new StringReader(GOLF_XML)))
        .isInstanceOf(UnmarshalException.class)
        .hasMessageContaining("unexpected element (uri:\"\", local:\"car\")");
  }

  @Test
  void unmarshal() throws JAXBException {
    Car car = carXmlMapper.unmarshal(GOLF_XML);

    assertThat(car.getId()).isEqualTo("DEF-456");
    assertThat(car.getMake()).isEqualTo("Golf");
    assertThat(car.getManufacturer()).isEqualTo("Volkswagen");
  }

  @Test
  void unmarshalAcceptsAnyRootElementName() throws JAXBException {
    Car car = carXmlMapper.unmarshal("<truck id=\"GHI-789\"><make>Actros</make></truck>");

    assertThat(car.getMake()).isEqualTo("Actros");
  }
}
