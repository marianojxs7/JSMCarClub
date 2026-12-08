package com.jsmcarclub.jsmcarclub.service;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class MensajeService {

    private final MessageSource messageSource;

    public MensajeService(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String obtener(String clave, Object... argumentos) {

        return messageSource.getMessage(
                clave,
                argumentos,
                clave,
                LocaleContextHolder.getLocale());
    }
}