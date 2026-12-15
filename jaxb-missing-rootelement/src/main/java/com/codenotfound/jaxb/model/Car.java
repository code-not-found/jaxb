package com.codenotfound.jaxb.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;

// note: no @XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class Car {

  @XmlAttribute
  private String id;

  @XmlElement
  private String make;

  @XmlElement
  private String manufacturer;

  // used by JAXB when it unmarshals
  private Car() {
  }

  public Car(String id, String make, String manufacturer) {
    this.id = id;
    this.make = make;
    this.manufacturer = manufacturer;
  }

  public String getId() {
    return id;
  }

  public String getMake() {
    return make;
  }

  public String getManufacturer() {
    return manufacturer;
  }

  @Override
  public String toString() {
    return "Car[id=" + id + ", make=" + make + ", manufacturer=" + manufacturer + "]";
  }
}
