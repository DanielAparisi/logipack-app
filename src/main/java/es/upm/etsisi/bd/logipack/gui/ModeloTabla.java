package es.upm.etsisi.bd.logipack.gui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Modelo de tabla de Swing genérico: muestra una lista de objetos, una fila por objeto, usando una
 * función que convierte cada objeto en los valores de sus columnas.
 */
class ModeloTabla<T> extends AbstractTableModel {

    private final String[] columnas;
    private final Function<T, Object[]> conversor;
    private List<T> filas = new ArrayList<>();

    ModeloTabla(Function<T, Object[]> conversor, String... columnas) {
        this.columnas = columnas;
        this.conversor = conversor;
    }

    void setFilas(List<T> filas) {
        this.filas = new ArrayList<>(filas);
        fireTableDataChanged();
    }

    List<T> getFilas() {
        return filas;
    }

    void anadir(T fila) {
        filas.add(fila);
        fireTableRowsInserted(filas.size() - 1, filas.size() - 1);
    }

    void quitar(int indice) {
        filas.remove(indice);
        fireTableRowsDeleted(indice, indice);
    }

    T getFila(int indice) {
        return filas.get(indice);
    }

    @Override
    public int getRowCount() {
        return filas.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int columna) {
        return columnas[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Object valor = conversor.apply(filas.get(fila))[columna];
        return valor == null ? "" : valor;
    }
}
