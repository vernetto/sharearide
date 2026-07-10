package com.sharearide.config;

import com.sharearide.common.SupportedLocale;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

/**
 * Resolves the request locale from {@code Accept-Language}, restricted to the six languages
 * ShareARide ships translations for, and wires Bean Validation's message interpolation to the
 * same Spring {@link MessageSource} so {@code {key}} validation messages are localized too.
 */
@Configuration
public class LocaleConfig {

    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setDefaultLocale(Locale.ENGLISH);
        List<Locale> supported =
                Arrays.stream(SupportedLocale.values()).map(SupportedLocale::toJavaLocale).toList();
        resolver.setSupportedLocales(supported);
        return resolver;
    }

    @Bean
    public LocalValidatorFactoryBean validator(MessageSource messageSource) {
        LocalValidatorFactoryBean bean = new LocalValidatorFactoryBean();
        bean.setValidationMessageSource(messageSource);
        return bean;
    }
}
