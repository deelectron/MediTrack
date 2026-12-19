package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

/** A human in the system. Encapsulated fields; every setter validates through {@link Validator}. */
public abstract class Person extends MedicalEntity {

    private String name;
    private int age;
    private String phone;
    private String email;

    protected Person(int id, String name, int age, String phone, String email) throws InvalidDataException {
        super(id);                 // constructor chaining up the hierarchy
        setName(name);
        setAge(age);
        setPhone(phone);
        setEmail(email);
    }

    /** Role label ("Doctor", "Patient"); resolved at runtime (dynamic dispatch). */
    public abstract String getRole();

    public String getName() {
        return name;
    }

    // setters are final so the constructor can safely call them
    public final void setName(String name) throws InvalidDataException {
        this.name = Validator.requireNonBlank(name, "Name");
    }

    public int getAge() {
        return age;
    }

    public final void setAge(int age) throws InvalidDataException {
        this.age = Validator.validateAge(age);
    }

    public String getPhone() {
        return phone;
    }

    public final void setPhone(String phone) throws InvalidDataException {
        this.phone = Validator.validatePhone(phone);
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) throws InvalidDataException {
        this.email = Validator.validateEmail(email);
    }

    @Override
    public String getDisplayInfo() {
        return getRole() + " #" + getId() + " " + name + " (age " + age + ")";
    }
}
