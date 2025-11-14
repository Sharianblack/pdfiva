package controllers;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import models.DetalleCarro;
import models.ItemCarro;
import services.LoginService;
import services.LoginServiceImplement;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;

/**
 * Servlet para generar y descargar la factura en PDF del carrito de compras
 */
@WebServlet("/descargar-factura")
public class GenerarFacturaPdfServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Obtener la sesión y el carrito
        HttpSession session = req.getSession();
        DetalleCarro detalleCarro = (DetalleCarro) session.getAttribute("carro");

        // Obtener el usuario logueado
        LoginService auth = new LoginServiceImplement();
        Optional<String> usernameOptional = auth.getUsername(req);

        // Validar que hay productos en el carrito
        if (detalleCarro == null || detalleCarro.getItem().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/ver-carro");
            return;
        }

        // Configurar la respuesta para descargar PDF
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=factura_" + System.currentTimeMillis() + ".pdf");

        try {
            // Crear el documento PDF
            Document document = new Document(PageSize.A4);
            OutputStream out = resp.getOutputStream();
            PdfWriter.getInstance(document, out);

            document.open();

            // ===== ENCABEZADO DE LA FACTURA =====
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, new BaseColor(0, 255, 0));
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.BLACK);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.BLACK);
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.BLACK);

            // Título principal
            Paragraph title = new Paragraph("FACTURA DE COMPRA", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Información de la factura
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            String fecha = sdf.format(new Date());
            String numeroFactura = "F-" + System.currentTimeMillis();

            Paragraph infoFactura = new Paragraph();
            infoFactura.add(new Chunk("Número de Factura: ", boldFont));
            infoFactura.add(new Chunk(numeroFactura + "\n", normalFont));
            infoFactura.add(new Chunk("Fecha: ", boldFont));
            infoFactura.add(new Chunk(fecha + "\n", normalFont));

            if (usernameOptional.isPresent()) {
                infoFactura.add(new Chunk("Cliente: ", boldFont));
                infoFactura.add(new Chunk(usernameOptional.get() + "\n", normalFont));
            }

            infoFactura.setSpacingAfter(20);
            document.add(infoFactura);

            // Línea separadora
            document.add(new Paragraph("_____________________________________________________________"));
            document.add(Chunk.NEWLINE);

            // ===== TABLA DE PRODUCTOS =====
            PdfPTable table = new PdfPTable(5); // 5 columnas
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            table.setSpacingAfter(20);

            // Definir anchos de columnas
            float[] columnWidths = {1.5f, 3f, 2f, 2f, 2f};
            table.setWidths(columnWidths);

            // Encabezados de la tabla con fondo verde
            BaseColor headerColor = new BaseColor(0, 200, 0);
            Font tableHeaderFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);

            String[] headers = {"ID", "Nombre", "Precio", "Cantidad", "Subtotal"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, tableHeaderFont));
                cell.setBackgroundColor(headerColor);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(8);
                table.addCell(cell);
            }

            // Agregar productos a la tabla
            for (ItemCarro item : detalleCarro.getItem()) {
                // ID Producto
                PdfPCell cellId = new PdfPCell(new Phrase(String.valueOf(item.getProducto().getIdProducto()), normalFont));
                cellId.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellId.setPadding(5);
                table.addCell(cellId);

                // Nombre
                PdfPCell cellNombre = new PdfPCell(new Phrase(item.getProducto().getNombre(), normalFont));
                cellNombre.setPadding(5);
                table.addCell(cellNombre);

                // Precio
                PdfPCell cellPrecio = new PdfPCell(new Phrase("$" + String.format("%.2f", item.getProducto().getPrecio()), normalFont));
                cellPrecio.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cellPrecio.setPadding(5);
                table.addCell(cellPrecio);

                // Cantidad
                PdfPCell cellCantidad = new PdfPCell(new Phrase(String.valueOf(item.getCantidad()), normalFont));
                cellCantidad.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellCantidad.setPadding(5);
                table.addCell(cellCantidad);

                // Subtotal
                PdfPCell cellSubtotal = new PdfPCell(new Phrase("$" + String.format("%.2f", item.getSubtotal()), normalFont));
                cellSubtotal.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cellSubtotal.setPadding(5);
                table.addCell(cellSubtotal);
            }

            document.add(table);

            // ===== TOTALES =====
            PdfPTable tableTotales = new PdfPTable(2);
            tableTotales.setWidthPercentage(50);
            tableTotales.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tableTotales.setWidths(new float[]{3f, 2f});

            // Subtotal
            PdfPCell cellSubtotalLabel = new PdfPCell(new Phrase("Subtotal:", boldFont));
            cellSubtotalLabel.setBorder(Rectangle.NO_BORDER);
            cellSubtotalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellSubtotalLabel.setPadding(5);
            tableTotales.addCell(cellSubtotalLabel);

            PdfPCell cellSubtotalValue = new PdfPCell(new Phrase("$" + String.format("%.2f", detalleCarro.getSubtotal()), normalFont));
            cellSubtotalValue.setBorder(Rectangle.NO_BORDER);
            cellSubtotalValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellSubtotalValue.setPadding(5);
            tableTotales.addCell(cellSubtotalValue);

            // IVA
            PdfPCell cellIvaLabel = new PdfPCell(new Phrase("IVA (15%):", boldFont));
            cellIvaLabel.setBorder(Rectangle.NO_BORDER);
            cellIvaLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellIvaLabel.setPadding(5);
            tableTotales.addCell(cellIvaLabel);

            PdfPCell cellIvaValue = new PdfPCell(new Phrase("$" + String.format("%.2f", detalleCarro.getIva()), normalFont));
            cellIvaValue.setBorder(Rectangle.NO_BORDER);
            cellIvaValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellIvaValue.setPadding(5);
            tableTotales.addCell(cellIvaValue);

            // Total
            Font totalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, new BaseColor(0, 150, 0));
            PdfPCell cellTotalLabel = new PdfPCell(new Phrase("TOTAL:", totalFont));
            cellTotalLabel.setBorder(Rectangle.TOP);
            cellTotalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellTotalLabel.setPadding(8);
            tableTotales.addCell(cellTotalLabel);

            PdfPCell cellTotalValue = new PdfPCell(new Phrase("$" + String.format("%.2f", detalleCarro.getTotal()), totalFont));
            cellTotalValue.setBorder(Rectangle.TOP);
            cellTotalValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellTotalValue.setPadding(8);
            tableTotales.addCell(cellTotalValue);

            document.add(tableTotales);

            // Pie de página
            document.add(Chunk.NEWLINE);
            document.add(Chunk.NEWLINE);
            Paragraph footer = new Paragraph("Gracias por su compra", new Font(Font.FontFamily.HELVETICA, 10, Font.ITALIC, BaseColor.GRAY));
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            // Cerrar el documento
            document.close();
            out.close();

        } catch (DocumentException e) {
            throw new IOException("Error al generar el PDF", e);
        }
    }
}