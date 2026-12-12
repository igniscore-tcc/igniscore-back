package com.igniscore.api.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendRecoveryLink(String recipient, String token) {
        String recoveryLink = "https://app.igniscore.com.br/reset-password?token=" + token;

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(recipient);
            helper.setSubject("Recuperação de Senha - Igniscore");
            helper.setFrom("Igniscore <suporteigniscore@gmail.com>");

            String htmlContent = buildHtmlTemplate(recoveryLink);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Falha ao enviar e-mail de recuperação", e);
        }
    }

    public void sendVerificationCode(String recipient, String code) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(recipient);
            helper.setSubject("Verificação de E-mail - Igniscore");
            helper.setFrom("Igniscore <suporteigniscore@gmail.com>");

            String htmlContent = buildVerificationHtmlTemplate(code);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Falha ao enviar e-mail de verificação", e);
        }
    }

    public void sendTemporaryPassword(String recipient, String name, String temporaryPassword) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(recipient);
            helper.setSubject("Acesso ao Igniscore - Senha temporária");
            helper.setFrom("Igniscore <suporteigniscore@gmail.com>");

            String htmlContent = buildTemporaryPasswordHtmlTemplate(
                    name,
                    temporaryPassword
            );

            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Falha ao enviar senha temporária", e);
        }
    }

    private String buildHtmlTemplate(String url) {
        String logoUrl = "https://front-end-tcc-lovat.vercel.app/_next/image?url=%2Figniscore.png&w=48&q=75";

        return "<div style=\"font-family: 'Segoe UI', Helvetica, Arial, sans-serif; background-color: #f9f9f9; padding: 40px 10px; color: #333;\">" +
                "  <div style=\"max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); overflow: hidden;\">" +

                "    <div style=\"background-color: #6D28D9; padding: 25px; text-align: center;\">" +
                "      <img src=\"" + logoUrl + "\" alt=\"Igniscore Logo\" style=\"max-height: 50px; display: inline-block; vertical-align: middle;\" />" +
                "    </div>" +

                "    <div style=\"padding: 40px 30px; line-height: 1.6;\">" +
                "      <h2 style=\"color: #1a1a2e; margin-top: 0; font-size: 20px;\">Olá,</h2>" +
                "      <p style=\"font-size: 16px; color: #555;\">Você recebeu este e-mail porque solicitou a redefinição de senha para a sua conta no Igniscore.</p>" +
                "      <p style=\"font-size: 16px; color: #555;\">Clique no botão abaixo para escolher uma nova senha de acesso. Este link é válido por apenas 15 minutos.</p>" +
                "      " +

                "      <div style=\"text-align: center; margin: 35px 0;\">" +
                "        <a href=\"" + url + "\" style=\"background-color: #FF5A1F; color: #ffffff; padding: 14px 30px; font-size: 16px; font-weight: bold; border-radius: 5px; text-decoration: none; display: inline-block; box-shadow: 0 4px 6px rgba(255, 90, 31, 0.2);\">Redefinir Minha Senha</a>" +
                "      </div>" +
                "      " +
                "      <p style=\"font-size: 14px; color: #888;\">Se você não solicitou essa alteração, nenhuma ação é necessária e você pode desconsiderar esta mensagem com segurança.</p>" +
                "    </div>" +

                "    <div style=\"background-color: #f1f2f6; padding: 20px; text-align: center; font-size: 12px; color: #a4b0be; border-top: 1px solid #e4e7eb;\">" +
                "      <p style=\"margin: 0;\">&copy; " + java.time.Year.now().getValue() + " Igniscore. Todos os direitos reservados.</p>" +
                "      <p style=\"margin: 5px 0 0 0;\">Por favor, não responda a este e-mail automático.</p>" +
                "    </div>" +
                "  </div>" +
                "</div>";
    }

    private String buildVerificationHtmlTemplate(String code) {
        String logoUrl = "https://front-end-tcc-lovat.vercel.app/_next/image?url=%2Figniscore.png&w=48&q=75";

        return "<div style=\"font-family: 'Segoe UI', Helvetica, Arial, sans-serif; background-color: #f9f9f9; padding: 40px 10px; color: #333;\">" +
                "  <div style=\"max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); overflow: hidden;\">" +

                "    <div style=\"background-color: #6D28D9; padding: 25px; text-align: center;\">" +
                "      <img src=\"" + logoUrl + "\" alt=\"Igniscore Logo\" style=\"max-height: 50px; display: inline-block; vertical-align: middle;\" />" +
                "    </div>" +

                "    <div style=\"padding: 40px 30px; line-height: 1.6;\">" +
                "      <h2 style=\"color: #1a1a2e; margin-top: 0; font-size: 20px;\">Olá,</h2>" +
                "      <p style=\"font-size: 16px; color: #555;\">Obrigado por se cadastrar no Igniscore! Para ativar a sua conta, utilize o código de verificação abaixo:</p>" +
                "      " +

                "      <div style=\"text-align: center; margin: 35px 0;\">" +
                "        <span style=\"background-color: #f1f2f6; color: #1a1a2e; padding: 15px 35px; font-size: 24px; font-weight: bold; border-radius: 5px; letter-spacing: 6px; border: 1px dashed #6D28D9; display: inline-block;\">" + code + "</span>" +
                "      </div>" +
                "      " +
                "      <p style=\"font-size: 16px; color: #555;\">Este código é válido por apenas 15 minutos.</p>" +
                "      <p style=\"font-size: 14px; color: #888;\">Se você não realizou este cadastro, por favor desconsidere este e-mail.</p>" +
                "    </div>" +

                "    <div style=\"background-color: #f1f2f6; padding: 20px; text-align: center; font-size: 12px; color: #a4b0be; border-top: 1px solid #e4e7eb;\">" +
                "      <p style=\"margin: 0;\">&copy; " + java.time.Year.now().getValue() + " Igniscore. Todos os direitos reservados.</p>" +
                "      <p style=\"margin: 5px 0 0 0;\">Por favor, não responda a este e-mail automático.</p>" +
                "    </div>" +
                "  </div>" +
                "</div>";
    }

    private String buildTemporaryPasswordHtmlTemplate(
            String name,
            String temporaryPassword
    ) {
        String logoUrl = "https://front-end-tcc-lovat.vercel.app/_next/image?url=%2Figniscore.png&w=48&q=75";

        return "<div style=\"font-family: 'Segoe UI', Helvetica, Arial, sans-serif; background-color: #f9f9f9; padding: 40px 10px; color: #333;\">" +

                "  <div style=\"max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); overflow: hidden;\">" +

                "    <div style=\"background-color: #6D28D9; padding: 25px; text-align: center;\">" +
                "      <img src=\"" + logoUrl + "\" alt=\"Igniscore Logo\" style=\"max-height: 50px; display: inline-block; vertical-align: middle;\" />" +
                "    </div>" +

                "    <div style=\"padding: 40px 30px; line-height: 1.6;\">" +

                "      <h2 style=\"color: #1a1a2e; margin-top: 0; font-size: 20px;\">Olá, " + name + "!</h2>" +

                "      <p style=\"font-size: 16px; color: #555;\">" +
                "        Sua conta de funcionário foi criada no Igniscore." +
                "        Para acessar o sistema pela primeira vez, utilize a senha temporária abaixo." +
                "      </p>" +

                "      <div style=\"text-align: center; margin: 35px 0;\">" +
                "        <span style=\"background-color: #f1f2f6; color: #1a1a2e; padding: 15px 30px; font-size: 24px; font-weight: bold; border-radius: 5px; letter-spacing: 4px; border: 1px dashed #6D28D9; display: inline-block;\">" +
                temporaryPassword +
                "        </span>" +
                "      </div>" +

                "      <p style=\"font-size: 16px; color: #555;\">" +
                "        Essa é uma senha temporária. Após entrar no sistema, recomendamos que você altere sua senha para uma senha pessoal e segura." +
                "      </p>" +

                "      <p style=\"font-size: 14px; color: #888;\">" +
                "        Se você não esperava receber este e-mail, entre em contato com o responsável pela sua empresa." +
                "      </p>" +

                "    </div>" +

                "    <div style=\"background-color: #f1f2f6; padding: 20px; text-align: center; font-size: 12px; color: #a4b0be; border-top: 1px solid #e4e7eb;\">" +
                "      <p style=\"margin: 0;\">&copy; " + java.time.Year.now().getValue() + " Igniscore. Todos os direitos reservados.</p>" +
                "      <p style=\"margin: 5px 0 0 0;\">Por favor, não responda a este e-mail automático.</p>" +
                "    </div>" +

                "  </div>" +
                "</div>";
    }


    public void sendExpirationNotification(
            String recipient,
            String clientName,
            java.time.LocalDate dueDate,
            String category
    ) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(recipient);
            helper.setSubject("Alerta de vencimento - IgnisCore");
            helper.setFrom("Igniscore <suporteigniscore@gmail.com>");

            String formattedDate = dueDate.format(
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
            );

            String htmlContent = """
                <div style="font-family: Arial, sans-serif; background-color: #f5f5f5; padding: 35px 15px; color: #333;">
                    <div style="max-width: 600px; margin: auto; background: #ffffff; border-radius: 8px; overflow: hidden;">
                        <div style="background: #FF5A1F; padding: 25px; text-align: center; color: white;">
                            <h2 style="margin: 0;">Alerta de vencimento</h2>
                        </div>

                        <div style="padding: 30px; line-height: 1.6;">
                            <h3 style="color: #1a1a2e;">Atenção!</h3>

                            <p>Um equipamento ou serviço vinculado a uma venda está próximo do vencimento.</p>

                            <p><strong>Cliente:</strong> %s</p>
                            <p><strong>Data de vencimento:</strong> %s</p>
                            <p><strong>Categoria do alerta:</strong> %s</p>

                            <p>Recomendamos verificar o registro no painel do IgnisCore e tomar as providências necessárias.</p>
                        </div>

                        <div style="background: #f1f2f6; padding: 18px; text-align: center; font-size: 12px; color: #777;">
                            © %d IgnisCore. Todos os direitos reservados.
                            <br>Este é um e-mail automático. Não responda.
                        </div>
                    </div>
                </div>
                """.formatted(
                    escapeHtml(clientName),
                    formattedDate,
                    escapeHtml(formatExpirationCategory(category)),
                    java.time.Year.now().getValue()
            );

            helper.setText(htmlContent, true);
            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException(
                    "Failed to send expiration notification",
                    e
            );
        }
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String formatExpirationCategory(String category) {
        return switch (category) {
            case "EXPIRED" -> "Vencido";
            case "ONE_DAY" -> "Vence em 1 dia";
            case "SEVEN_DAYS" -> "Vence em até 7 dias";
            case "FIFTEEN_DAYS" -> "Vence em até 15 dias";
            case "THIRTY_DAYS" -> "Vence em até 30 dias";
            case "NORMAL" -> "Dentro do prazo";
            default -> "Prazo não identificado";
        };
    }
}
