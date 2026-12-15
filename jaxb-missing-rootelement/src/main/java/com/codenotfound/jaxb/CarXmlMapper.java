package com.codenotfound.jaxb;

import java.io.StringReader;
import java.io.StringWriter;

import javax.xml.namespace.QName;
import javax.xml.transform.stream.StreamSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.codenotfound.jaxb.model.Car;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

public class CarXmlMapper {

  private static final Logger LOGGER = LoggerFactory.getLogger(CarXmlMapper.class);

  // the name of the root element, which Car can't provide without @XmlRootElement
  private static final QName CAR = new QName("car");

  private final JAXBContext jaxbContext;

  public CarXmlMapper() throws JAXBException {
    jaxbContext = JAXBContext.newInstance(Car.class);
  }

  public String marshal(Car car) throws JAXBException {
    Marshaller marshaller = jaxbContext.createMarshaller();
    marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);

    JAXBElement<Car> root = new JAXBElement<>(CAR, Car.class, car);

    StringWriter writer = new StringWriter();
    marshaller.marshal(root, writer);
    String xml = writer.toString();

    LOGGER.info("marshalled {} to XML:\n{}", car, xml.strip());
    return xml;
  }

  public Car unmarshal(String xml) throws JAXBException {
    Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

    JAXBElement<Car> root =
        unmarshaller.unmarshal(new StreamSource(new StringReader(xml)), Car.class);
    Car car = root.getValue();

    LOGGER.info("unmarshalled {} from root element <{}>", car, root.getName());
    return car;
  }
}
