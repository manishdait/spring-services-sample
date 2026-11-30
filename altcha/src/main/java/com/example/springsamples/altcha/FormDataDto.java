package com.example.springsamples.altcha;

/**
 * Represents the data submitted through the public contact form.
 *
 * @param altcha the ALTCHA verification payload used to prevent automated submissions
 * @param name the name of the person submitting the form
 * @param message the message submitted through the contact form
 */
public record FormDataDto(String altcha, String name, String message) {}
