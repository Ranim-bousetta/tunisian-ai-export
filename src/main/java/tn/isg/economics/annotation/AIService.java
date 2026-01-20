package tn.isg.economics.annotation;

import java.lang.annotation.*;

/** Marks an AI service provider (metadata). */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface AIService {
    String provider();
    String version() default "1.0";
}
