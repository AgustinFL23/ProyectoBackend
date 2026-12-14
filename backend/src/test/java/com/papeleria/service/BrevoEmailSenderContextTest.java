package com.papeleria.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.web.client.RestClientAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class BrevoEmailSenderContextTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(RestClientAutoConfiguration.class))
            .withUserConfiguration(BrevoEmailSender.class);

    @Test
    void creaElProveedorBrevoConElBuilderDeSpring() {
        contextRunner
                .withPropertyValues(
                        "app.mail.provider=brevo",
                        "app.mail.brevo-api-key=api-key-de-prueba",
                        "app.mail.from=remitente@ejemplo.com",
                        "app.mail.from-name=Papelería")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(EmailSender.class);
                    assertThat(context.getBean(EmailSender.class)).isInstanceOf(BrevoEmailSender.class);
                });
    }
}
