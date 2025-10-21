package com.delogica.proyecto.util;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import java.util.HashSet;
import java.util.Set;

/**
 * Clase de utilidad para aplicar actualizaciones parciales 
 * a entidades.
 */
public final class UpdateUtils { // no se puede heredar
    /**
     * Constructor privado para evitar que esta clase de utilidad
     * sea instanciada.
     */
    private UpdateUtils() {
        throw new UnsupportedOperationException("Esta es una clase de utilidad y no puede ser instanciada.");
    }

    /**
     * Copia todas las propiedades no nulas de un objeto "fuente" (source)
     * a un objeto "destino" (target).
     *
     * @param source El objeto que contiene los datos a actualizar 
     * (mapeado desde un DTO, puede tener nulos).
     * @param target La entidad existente que será actualizada 
     * (obtenida de la base de datos).
     */
    public static void merge(Object source, Object target) {
        String[] nullPropertyNames = getNullPropertyNames(source);
        BeanUtils.copyProperties(source, target, nullPropertyNames);
    }

    /**
     * Obtiene los nombres de todas las propiedades de un objeto
     * cuyo valor es 'null'.
     *
     * @param source El objeto a inspeccionar.
     * @return Un array de Strings con los nombres de las propiedades nulas.
     */
    private static String[] getNullPropertyNames(Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();

        Set<String> emptyNames = new HashSet<>();
        for (java.beans.PropertyDescriptor pd : pds) {
            // Comprueba si el valor de la propiedad es null
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) {
                emptyNames.add(pd.getName());
            }
        }

        String[] result = new String[emptyNames.size()];
        return emptyNames.toArray(result);
    }
    
}
