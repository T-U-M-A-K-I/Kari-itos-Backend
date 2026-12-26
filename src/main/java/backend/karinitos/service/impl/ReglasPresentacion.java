package backend.karinitos.service.impl;

import backend.karinitos.exception.ReglaNegocioException;
import backend.karinitos.exception.PresentacionInvalidaException;
import backend.karinitos.model.ValoresAtributoModel;

import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

final class ReglasPresentacion {

    static String limpiar(String texto) {

        if (texto == null) {
            return null;
        }

        String s = Normalizer.normalize(texto, Normalizer.Form.NFC)
                .replaceAll("(?U)\\s+", " ")
                .strip();

        if (s.indexOf(0) >= 0) {
            throw new PresentacionInvalidaException("Texto inválido");
        }

        return s.isEmpty() ? null : s;
    }

    static String identificador(String texto, boolean sku) {

        String s = limpiar(texto);

        if (s == null) {
            return null;
        }

        if (!s.matches("[A-Za-z0-9][A-Za-z0-9._-]*")) {
            throw new PresentacionInvalidaException(
                    "Código inválido. Usa letras, números, punto, guion o guion bajo"
            );
        }

        return sku ? s.toUpperCase(Locale.ROOT) : s;
    }

    static String prefijo(String categoria) {

        String base = Normalizer.normalize(categoria, Normalizer.Form.NFD)
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]", "");

        return (base + "XXX").substring(0, 3);
    }

    static Set<Long> ids(Collection<ValoresAtributoModel> valores) {

        return valores.stream()
                .map(ValoresAtributoModel::getIdValor)
                .collect(Collectors.toSet());
    }

    static void validarOpciones(Collection<ValoresAtributoModel> opciones) {

        Set<Long> atributos = new HashSet<>();

        for (var v : opciones) {

            if (!v.isActivo() || !v.getAtributo().isActivo()) {
                throw new ReglaNegocioException(
                        "El valor o su atributo está inactivo"
                );
            }

            if (!atributos.add(v.getAtributo().getIdAtributo())) {
                throw new ReglaNegocioException(
                        "Solo se admite un valor por atributo"
                );
            }
        }
    }

    static void reservar(Set<Set<Long>> ocupadas, Set<Long> nueva) {

        if ((!ocupadas.isEmpty() && nueva.isEmpty())
                || ocupadas.contains(Set.of())) {

            throw new ReglaNegocioException(
                    "Una presentación sin atributos debe ser la única del producto"
            );
        }

        if (!ocupadas.add(Set.copyOf(nueva))) {

            throw new ReglaNegocioException(
                    "Esa combinación ya existe para el producto"
            );
        }
    }
}