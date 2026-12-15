package com.codenotfound.jaxb;

import java.io.StringReader;

import com.codenotfound.jaxb.model.Car;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

public class CarUnmarshaller {

  // thread-safe and expensive to create: create it once and reuse it
  private final JAXBContext jaxbContext;

  public CarUnmarshaller() throws JAXBException {
    jaxbContext = JAXBContext.newInstance(Car.class);
  }

  public Car unmarshal(String xml) throws JAXBException {
    // not thread-safe, but cheap to create: create one per call
    Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

    return (Car) unmarshaller.unmarshal(new StringReader(xml));
  }
}
