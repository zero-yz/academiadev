package infrastructure.utils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.StringJoiner;

public class GenericCsvExporter {

    public static <T> String exportar(List<T> dados, List<String> colunas) {
        if (dados == null || dados.isEmpty() || colunas == null || colunas.isEmpty()) {
            return "Sem dados para exportar.";
        }

        StringBuilder sb = new StringBuilder();

        StringJoiner header = new StringJoiner(",");
        for (String col : colunas) {
            header.add(col);
        }
        sb.append(header).append("\n");

        for (T item : dados) {
            StringJoiner row = new StringJoiner(",");
            Class<?> clazz = item.getClass();

            for (String col : colunas) {
                try {
                    Field field = buscarCampoNaHierarquia(clazz, col.trim());
                    field.setAccessible(true);
                    Object valor = field.get(item);
                    row.add(valor != null ? valor.toString() : "");
                } catch (Exception e) {
                    row.add("N/A");
                }
            }
            sb.append(row).append("\n");
        }

        return sb.toString();
    }

    private static Field buscarCampoNaHierarquia(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> atual = clazz;
        while (atual != null) {
            try {
                return atual.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                atual = atual.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }
}
