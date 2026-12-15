package com.codenotfound.jaxb.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "car")
@XmlAccessorType(XmlAccessType.FIELD)
public class Car {

  @XmlAttribute
  private String id;

  @XmlElement
  private String make;

  @XmlElement
  private String manufacturer;

  public String getId() {
    return id;
  }

  public String getMake() {
    return make;
  }

  public String getManufacturer() {
    return manufacturer;
  }
}
