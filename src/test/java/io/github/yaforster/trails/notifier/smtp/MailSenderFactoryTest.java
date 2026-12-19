package io.github.yaforster.trails.notifier.smtp;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mail.javamail.JavaMailSenderImpl;

class MailSenderFactoryTest {

    @org.junit.jupiter.api.DisplayName("STARTTLS configures the required SMTP property")
    @ParameterizedTest(name = "{0} = {1}")
    @CsvSource({"mail.smtp.starttls.enable, true", "mail.smtp.starttls.required, true",
            "mail.smtp.ssl.checkserveridentity, true", "mail.smtp.connectiontimeout, 1000", "mail.smtp.timeout, 2000",
            "mail.smtp.writetimeout, 3000"})
    void shouldConfigureStartTlsProperty(String property, String value) {
        MailProperties settings = new MailProperties("smtp.example.test", 587, "sender@example.test", List.of(),
                TLSMode.STARTTLS, new Authentication("mailer", "secret"), Duration.ofSeconds(1), Duration.ofSeconds(2),
                Duration.ofSeconds(3));
        JavaMailSenderImpl sender = MailSenderFactory.create(settings);

        assertThat(sender.getJavaMailProperties()).containsEntry(property, value);
    }

    @org.junit.jupiter.api.DisplayName("STARTTLS does not enable implicit TLS")
    @Test
    void shouldNotEnableImplicitTlsForStartTls() {
        MailProperties settings = new MailProperties("smtp.example.test", 587, "sender@example.test", List.of(),
                TLSMode.STARTTLS, new Authentication("mailer", "secret"), Duration.ofSeconds(1), Duration.ofSeconds(2),
                Duration.ofSeconds(3));
        JavaMailSenderImpl sender = MailSenderFactory.create(settings);

        assertThat(sender.getJavaMailProperties()).doesNotContainKey("mail.smtp.ssl.enable");
    }

    @org.junit.jupiter.api.DisplayName("Should use TLS from connection start when configured")
    @Test
    void shouldUseTlsFromConnectionStartWhenConfigured() {
        MailProperties settings = new MailProperties("smtp.example.test", 587, "sender@example.test", List.of(),
                TLSMode.IMPLICIT, new Authentication("mailer", "secret"), Duration.ofSeconds(1), Duration.ofSeconds(2),
                Duration.ofSeconds(3));
        JavaMailSenderImpl sender = MailSenderFactory.create(settings);

        assertThat(sender.getJavaMailProperties()).containsEntry("mail.smtp.ssl.enable", "true");
    }

    @org.junit.jupiter.api.DisplayName("Implicit TLS verifies server identity")
    @Test
    void shouldVerifyServerIdentityForImplicitTls() {
        MailProperties settings = new MailProperties("smtp.example.test", 587, "sender@example.test", List.of(),
                TLSMode.IMPLICIT, new Authentication("mailer", "secret"), Duration.ofSeconds(1), Duration.ofSeconds(2),
                Duration.ofSeconds(3));
        JavaMailSenderImpl sender = MailSenderFactory.create(settings);

        assertThat(sender.getJavaMailProperties()).containsEntry("mail.smtp.ssl.checkserveridentity", "true");
    }

    @org.junit.jupiter.api.DisplayName("Implicit TLS does not enable STARTTLS")
    @Test
    void shouldNotEnableStartTlsForImplicitTls() {
        MailProperties settings = new MailProperties("smtp.example.test", 587, "sender@example.test", List.of(),
                TLSMode.IMPLICIT, new Authentication("mailer", "secret"), Duration.ofSeconds(1), Duration.ofSeconds(2),
                Duration.ofSeconds(3));
        JavaMailSenderImpl sender = MailSenderFactory.create(settings);

        assertThat(sender.getJavaMailProperties()).doesNotContainKey("mail.smtp.starttls.enable");
    }

}
