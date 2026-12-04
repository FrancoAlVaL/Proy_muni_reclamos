package com.GRQ_proyMuni.demo.controller;

import com.GRQ_proyMuni.demo.entity.Reclamo;
import com.GRQ_proyMuni.demo.service.ReclamoService;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.awt.Color;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/** Reportes de estadísticas en Excel (XLSX) y PDF. Protegido por AuthInterceptor (/admin/**). */
@Controller
@RequestMapping("/admin/estadisticas")
public class ReporteEstadisticasController {

    private static final String[] MESES = {"Ene", "Feb", "Mar", "Abr", "May", "Jun",
            "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"};
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Color ROJO = new Color(200, 16, 46);

    private final ReclamoService reclamoService;

    public ReporteEstadisticasController(ReclamoService reclamoService) {
        this.reclamoService = reclamoService;
    }

    // ============================ EXCEL ============================
    @GetMapping("/exportar/excel")
    public void exportarExcel(@RequestParam(required = false, defaultValue = "2026") Integer año,
                              HttpServletResponse response) throws IOException {
        List<Reclamo> reclamos = reclamosDelAño(año);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=estadisticas_" + año + ".xlsx");
        try (Workbook wb = new XSSFWorkbook()) {
            CellStyle header = estiloEncabezado(wb);
            hoja(wb, header, "Resumen", new String[]{"Indicador", "Valor"}, resumen(reclamos));
            hoja(wb, header, "Por mes",
                    new String[]{"Mes", "Total", "Pendiente", "En proceso", "Resuelto", "Anulado"},
                    porMes(reclamos));
            hoja(wb, header, "Por estado",
                    new String[]{"Estado", "Cantidad", "Porcentaje"}, porEstado(reclamos));
            hoja(wb, header, "Por categoría",
                    new String[]{"Categoría", "Cantidad", "Porcentaje"},
                    agrupado(reclamos, r -> r.getCategoria().getNombreCategoria()));
            hoja(wb, header, "Por área",
                    new String[]{"Área", "Cantidad", "Porcentaje"},
                    agrupado(reclamos, r -> r.getArea().getNombreArea()));
            hoja(wb, header, "Detalle",
                    new String[]{"Expediente", "Fecha registro", "Ciudadano", "Documento", "Asunto",
                            "Categoría", "Estado", "Área", "Prioridad", "Fecha cierre", "Días de atención"},
                    detalle(reclamos));
            wb.write(response.getOutputStream());
        }
    }

    // ============================ PDF ============================
    @GetMapping("/exportar/pdf")
    public void exportarPdf(@RequestParam(required = false, defaultValue = "2026") Integer año,
                            HttpServletResponse response) throws IOException {
        List<Reclamo> reclamos = reclamosDelAño(año);
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=estadisticas_" + año + ".pdf");
        Document doc = new Document(PageSize.A4.rotate(), 30, 30, 30, 30);
        try {
            PdfWriter.getInstance(doc, response.getOutputStream());
            doc.open();
            doc.add(new Paragraph("Estadísticas de reclamos " + año,
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, ROJO)));
            doc.add(new Paragraph("Generado: " + LocalDateTime.now().format(FMT)
                    + "   |   Total: " + reclamos.size(),
                    FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY)));
            seccion(doc, "Resumen",
                    tabla(new String[]{"Indicador", "Valor"}, texto(resumen(reclamos)), new float[]{3, 1}));
            seccion(doc, "Reclamos por mes",
                    tabla(new String[]{"Mes", "Total", "Pendiente", "En proceso", "Resuelto", "Anulado"},
                            texto(porMes(reclamos)), new float[]{2, 1, 1, 1, 1, 1}));
            seccion(doc, "Por estado",
                    tabla(new String[]{"Estado", "Cantidad", "Porcentaje"},
                            texto(porEstado(reclamos)), new float[]{3, 1, 1}));
            seccion(doc, "Por categoría",
                    tabla(new String[]{"Categoría", "Cantidad", "Porcentaje"},
                            texto(agrupado(reclamos, r -> r.getCategoria().getNombreCategoria())),
                            new float[]{3, 1, 1}));
            seccion(doc, "Por área",
                    tabla(new String[]{"Área", "Cantidad", "Porcentaje"},
                            texto(agrupado(reclamos, r -> r.getArea().getNombreArea())),
                            new float[]{3, 1, 1}));
            doc.newPage();
            seccion(doc, "Detalle de reclamos",
                    tabla(new String[]{"Expediente", "Fecha", "Ciudadano", "Asunto", "Estado", "Área", "Prioridad"},
                            detallePdf(reclamos), new float[]{2.2f, 1.6f, 2.4f, 3.5f, 1.4f, 2f, 1.2f}));
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("No se pudo generar el PDF.", e);
        }
    }

    // ============================ DATOS ============================
    private List<Reclamo> reclamosDelAño(int año) {
        return reclamoService.listarTodos().stream()
                .filter(r -> r.getFechaRegistro() != null && r.getFechaRegistro().getYear() == año)
                .sorted(Comparator.comparing(Reclamo::getFechaRegistro))
                .toList();
    }

    private long contar(List<Reclamo> lista, String estado) {
        return lista.stream()
                .filter(r -> estado.equalsIgnoreCase(r.getEstado().getNombreEstado()))
                .count();
    }

    private double promedioDias(List<Reclamo> lista) {
        return lista.stream()
                .filter(r -> r.getFechaCierre() != null)
                .mapToLong(r -> Duration.between(r.getFechaRegistro(), r.getFechaCierre()).toDays())
                .average().orElse(0);
    }

    private List<Object[]> resumen(List<Reclamo> r) {
        long vencidos = r.stream().filter(x -> x.getFechaVencimiento() != null
                && x.getFechaVencimiento().isBefore(LocalDateTime.now())
                && !"Resuelto".equalsIgnoreCase(x.getEstado().getNombreEstado())
                && !"Anulado".equalsIgnoreCase(x.getEstado().getNombreEstado())).count();
        return List.of(
                new Object[]{"Total de reclamos", r.size()},
                new Object[]{"Pendientes", contar(r, "Pendiente")},
                new Object[]{"En proceso", contar(r, "En proceso")},
                new Object[]{"Resueltos", contar(r, "Resuelto")},
                new Object[]{"Anulados", contar(r, "Anulado")},
                new Object[]{"Vencidos", vencidos},
                new Object[]{"Días promedio de atención", Math.round(promedioDias(r) * 10) / 10.0});
    }

    private List<Object[]> porMes(List<Reclamo> reclamos) {
        List<Object[]> filas = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            final int mes = m;
            List<Reclamo> delMes = reclamos.stream()
                    .filter(r -> r.getFechaRegistro().getMonthValue() == mes).toList();
            filas.add(new Object[]{MESES[m - 1], delMes.size(), contar(delMes, "Pendiente"),
                    contar(delMes, "En proceso"), contar(delMes, "Resuelto"), contar(delMes, "Anulado")});
        }
        return filas;
    }

    private List<Object[]> porEstado(List<Reclamo> reclamos) {
        Map<String, Integer> orden = new HashMap<>();
        Map<String, Long> conteo = new HashMap<>();
        for (Reclamo r : reclamos) {
            String nombre = r.getEstado().getNombreEstado();
            conteo.merge(nombre, 1L, Long::sum);
            orden.putIfAbsent(nombre, r.getEstado().getOrdenSecuencia() == null
                    ? Integer.MAX_VALUE : r.getEstado().getOrdenSecuencia());
        }
        return conteo.entrySet().stream()
                .sorted(Comparator.<Map.Entry<String, Long>>comparingInt(e -> orden.get(e.getKey()))
                        .thenComparing(Map.Entry::getKey))
                .map(e -> new Object[]{e.getKey(), e.getValue(), porcentaje(e.getValue(), reclamos.size())})
                .toList();
    }

    private List<Object[]> agrupado(List<Reclamo> reclamos, Function<Reclamo, String> clave) {
        Map<String, Long> conteo = new HashMap<>();
        reclamos.forEach(r -> conteo.merge(clave.apply(r), 1L, Long::sum));
        return conteo.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(String.CASE_INSENSITIVE_ORDER))
                .map(e -> new Object[]{e.getKey(), e.getValue(), porcentaje(e.getValue(), reclamos.size())})
                .toList();
    }

    private String porcentaje(long cantidad, int total) {
        return String.format(Locale.ROOT, "%.1f%%", total == 0 ? 0 : cantidad * 100.0 / total);
    }

    private List<Object[]> detalle(List<Reclamo> reclamos) {
        return reclamos.stream().map(r -> new Object[]{
                r.getCodigoSeguimiento(),
                r.getFechaRegistro().format(FMT),
                r.getUsuario().getNombre() + " " + r.getUsuario().getApellidos(),
                r.getUsuario().getNumeroDocumento(),
                r.getAsunto(),
                r.getCategoria().getNombreCategoria(),
                r.getEstado().getNombreEstado(),
                r.getArea().getNombreArea(),
                r.getPrioridad(),
                r.getFechaCierre() == null ? "" : r.getFechaCierre().format(FMT),
                r.getFechaCierre() == null ? "" : Duration.between(r.getFechaRegistro(), r.getFechaCierre()).toDays()
        }).toList();
    }

    private List<String[]> detallePdf(List<Reclamo> reclamos) {
        return reclamos.stream().map(r -> new String[]{
                r.getCodigoSeguimiento(),
                r.getFechaRegistro().format(FMT),
                r.getUsuario().getNombre() + " " + r.getUsuario().getApellidos(),
                r.getAsunto(),
                r.getEstado().getNombreEstado(),
                r.getArea().getNombreArea(),
                r.getPrioridad() == null ? "" : r.getPrioridad()
        }).toList();
    }

    // ============================ HELPERS EXCEL ============================
    private CellStyle estiloEncabezado(Workbook wb) {
        CellStyle estilo = wb.createCellStyle();
        Font fuente = wb.createFont();
        fuente.setBold(true);
        fuente.setColor(IndexedColors.WHITE.getIndex());
        estilo.setFont(fuente);
        estilo.setFillForegroundColor(IndexedColors.DARK_RED.getIndex());
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estilo;
    }

    private void hoja(Workbook wb, CellStyle header, String nombre, String[] encabezados, List<Object[]> filas) {
        Sheet sheet = wb.createSheet(nombre);
        Row filaHeader = sheet.createRow(0);
        for (int i = 0; i < encabezados.length; i++) {
            Cell c = filaHeader.createCell(i);
            c.setCellValue(encabezados[i]);
            c.setCellStyle(header);
        }
        int indice = 1;
        for (Object[] fila : filas) {
            Row row = sheet.createRow(indice++);
            for (int i = 0; i < fila.length; i++) {
                Cell c = row.createCell(i);
                Object valor = fila[i];
                if (valor instanceof Number n) c.setCellValue(n.doubleValue());
                else c.setCellValue(valor == null ? "" : valor.toString());
            }
        }
        for (int i = 0; i < encabezados.length; i++) sheet.autoSizeColumn(i);
        sheet.createFreezePane(0, 1);
    }

    // ============================ HELPERS PDF ============================
    private List<String[]> texto(List<Object[]> filas) {
        return filas.stream().map(fila -> {
            String[] out = new String[fila.length];
            for (int i = 0; i < fila.length; i++) {
                Object v = fila[i];
                out[i] = v == null ? "" : (v instanceof Double d
                        ? String.format(Locale.ROOT, "%.1f", d) : String.valueOf(v));
            }
            return out;
        }).toList();
    }

    private void seccion(Document doc, String titulo, PdfPTable tabla) throws DocumentException {
        Paragraph p = new Paragraph(titulo, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, ROJO));
        p.setSpacingBefore(12);
        p.setSpacingAfter(6);
        doc.add(p);
        doc.add(tabla);
    }

    private PdfPTable tabla(String[] encabezados, List<String[]> filas, float[] anchos) {
        PdfPTable table = new PdfPTable(anchos);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        var fuenteHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        for (String h : encabezados) {
            PdfPCell celda = new PdfPCell(new Phrase(h, fuenteHeader));
            celda.setBackgroundColor(ROJO);
            celda.setPadding(5);
            table.addCell(celda);
        }
        var fuenteBody = FontFactory.getFont(FontFactory.HELVETICA, 8);
        boolean par = false;
        for (String[] fila : filas) {
            for (String valor : fila) {
                PdfPCell celda = new PdfPCell(new Phrase(valor, fuenteBody));
                celda.setPadding(4);
                if (par) celda.setBackgroundColor(new Color(245, 246, 249));
                table.addCell(celda);
            }
            par = !par;
        }
        if (filas.isEmpty()) {
            PdfPCell vacia = new PdfPCell(new Phrase("Sin datos para el año seleccionado.", fuenteBody));
            vacia.setColspan(encabezados.length);
            vacia.setPadding(6);
            table.addCell(vacia);
        }
        return table;
    }
}
