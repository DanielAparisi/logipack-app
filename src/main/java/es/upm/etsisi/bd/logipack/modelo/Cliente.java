package es.upm.etsisi.bd.logipack.modelo;

/**
 * Cliente de LogiPack Express (particular o empresa), tal y como lo devuelve la vista {@code v_cliente}.
 *
 * @param nif    NIF/NIE/CIF del cliente
 * @param nombre razón social (empresas) o nombre y apellidos (particulares)
 * @param tipo   {@code "Empresa"} o {@code "Particular"}
 */
public record Cliente(String nif, String nombre, String tipo) {

    public boolean esEmpresa() {
        return "Empresa".equals(tipo);
    }

    @Override
    public String toString() {
        return nombre + " (" + nif + ")";
    }
}
