package mail;

import config.WebMvcConfiguration;
import entity.user.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;

import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
//
//import org.thymeleaf.context.WebContext;
//import org.thymeleaf.web.servlet.JakartaServletWebApplication;
//import org.thymeleaf.web.servlet.JakartaServletWebExchange;


import org.thymeleaf.context.Context;

//import org.thymeleaf.spring6.context.SpringWebContext;
import util.Utils;

import java.util.HashMap;
import java.util.Map;

import static util.LocaleConstants.PORTUGUESE_BR;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Autowired
    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }




    public void sendConfirmationEmail(
            HttpServletRequest request, User user,
            Map<String, String> attributes
    ) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();

            MimeMessageHelper message = new MimeMessageHelper(
                    mimeMessage,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    WebMvcConfiguration.DEFAULT_CHAR_ENCODING
            );

            // ✅ Java 21–compatible Thymeleaf context
            Context context = new Context(Utils.localeParser(user.getLangKey()));
            attributes.forEach(context::setVariable);

            message.setTo(user.getUsername());
            message.setSubject(resolveSubject(user.getLangKey()));

            String htmlContent =
                    templateEngine.process("confirmation_email", context);

            message.setText(htmlContent, true);

            mailSender.send(mimeMessage);

            logger.info("Confirmation email sent to {}", user.getUsername());

        } catch (MailException | MessagingException ex) {
            logger.error(
                    "Failed to send confirmation email to {}",
                    user.getUsername(),
                    ex
            );
        }
    }


    private String resolveSubject(String langKey) {
        if (PORTUGUESE_BR.equals(langKey)) {
            return "spring-mvc-heroku - Confirmação de Cadastro";
        }
        return "spring-mvc-heroku - Register Confirmation";
    }

    public Map<String, String> getEmailAttributesMap() {
        return new HashMap<>();
    }
}
