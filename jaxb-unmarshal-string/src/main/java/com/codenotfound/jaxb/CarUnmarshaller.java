package com.codenotfound.jaxb;

import java.io.StringReader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.codenotfound.jaxb.model.Car;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

public class CarUnmarshaller {

  private static final Logger LOGGER = LoggerFactory.getLogger(CarUnmarshaller.class);

  // thread-safe and expensive to create: create it once and reuse it
  private final JAXBContext jaxbContext;

  public CarUnmarshaller() throws JAXBException {
    jaxbContext = JAXBContext.newInstance(Car.class);
  }

  public Car unmarshal(String xml) throws JAXBException {
    // not thread-safe, but cheap to create: create one per call
    Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

    Car car = (Car) unmarshaller.unmarshal(new StringReader(xml));

    LOGGER.info("unmarshalled {}", car);
    return car;
  }
}
