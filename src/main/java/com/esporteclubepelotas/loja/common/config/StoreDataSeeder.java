package com.esporteclubepelotas.loja.common.config;

import com.esporteclubepelotas.loja.modules.catalog.dto.CategoryDto;
import com.esporteclubepelotas.loja.modules.catalog.dto.ProductUpsertDto;
import com.esporteclubepelotas.loja.modules.catalog.dto.VariantRequestDto;
import com.esporteclubepelotas.loja.modules.catalog.entity.ProductVariant;
import com.esporteclubepelotas.loja.modules.catalog.repository.ProductCategoryRepository;
import com.esporteclubepelotas.loja.modules.catalog.repository.ProductRepository;
import com.esporteclubepelotas.loja.modules.catalog.repository.ProductVariantRepository;
import com.esporteclubepelotas.loja.modules.catalog.service.CategoryService;
import com.esporteclubepelotas.loja.modules.catalog.service.ProductService;
import com.esporteclubepelotas.loja.modules.inventory.entity.StockDocument;
import com.esporteclubepelotas.loja.modules.inventory.entity.StockDocumentItem;
import com.esporteclubepelotas.loja.modules.inventory.entity.StockMovement;
import com.esporteclubepelotas.loja.modules.inventory.repository.StockDocumentRepository;
import com.esporteclubepelotas.loja.modules.inventory.service.StockLedgerService;
import com.esporteclubepelotas.loja.modules.orders.service.StoreSettingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@Profile("!prod")
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class StoreDataSeeder implements CommandLineRunner {

    private final Environment environment;
    private final TransactionTemplate transactionTemplate;
    private final StoreSettingsService storeSettingsService;
    private final ProductCategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final StockDocumentRepository stockDocumentRepository;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final StockLedgerService stockLedgerService;

    @Value("${APP_STAGE:LOCAL}")
    private String appStage;

    @Override
    public void run(String... args) {
        if ("PROD".equalsIgnoreCase(appStage) || environment.acceptsProfiles(Profiles.of("prod"))) {
            return;
        }

        transactionTemplate.executeWithoutResult(status -> {
            storeSettingsService.getOrCreateDefault();

            if (productRepository.count() > 0) {
                return;
            }

            log.info("[StoreDataSeeder] Populando catálogo e estoque inicial da Loja Alcateia para testes locais...");

            String catCamisasId = findOrCreateCategory(
                    "Camisas de Jogo",
                    "Camisas oficiais de jogo e edições comemorativas do Lobo",
                    1);
            String catCasualId = findOrCreateCategory(
                    "Linha Casual",
                    "Peças de viagem, concentração, agasalhos e linha casual",
                    2);
            String catAcessoriosId = findOrCreateCategory(
                    "Acessórios",
                    "Bonés, copos térmicos, cachecóis e acessórios áureo-cerúleos",
                    3);
            String catInfantilFemId = findOrCreateCategory(
                    "Infantil & Feminino",
                    "Mantos e produtos oficiais da linha infantil e feminina",
                    4);

            List<ProductUpsertDto.ProductResponseDto> createdProducts = List.of(
                    productService.create(ProductUpsertDto.builder()
                            .name("Manto Oficial 1 Áureo-Cerúleo 2026")
                            .categoryId(catCamisasId)
                            .brand("Alcateia Oficial")
                            .description("Camisa titular oficial listrada em amarelo ouro e azul cerúleo com escudo bordado.")
                            .featured(true)
                            .active(true)
                            .variants(List.of(
                                    variant("ECP-MANTO-2026-P", "7891908100011", "P", "Áureo-Cerúleo", 135.00, 289.90, 249.90, 3),
                                    variant("ECP-MANTO-2026-M", "7891908100012", "M", "Áureo-Cerúleo", 135.00, 289.90, 249.90, 3),
                                    variant("ECP-MANTO-2026-G", "7891908100013", "G", "Áureo-Cerúleo", 135.00, 289.90, 249.90, 3),
                                    variant("ECP-MANTO-2026-GG", "7891908100014", "GG", "Áureo-Cerúleo", 135.00, 289.90, 249.90, 2)
                            ))
                            .build()),
                    productService.create(ProductUpsertDto.builder()
                            .name("Camisa Reserva Branca Centenário")
                            .categoryId(catCamisasId)
                            .brand("Alcateia Oficial")
                            .description("Segundo uniforme branco com detalhes áureo-cerúleos nas mangas e gola.")
                            .featured(true)
                            .active(true)
                            .variants(List.of(
                                    variant("ECP-RES-2026-P", "7891908200011", "P", "Branco", 130.00, 279.90, 239.90, 3),
                                    variant("ECP-RES-2026-M", "7891908200012", "M", "Branco", 130.00, 279.90, 239.90, 3),
                                    variant("ECP-RES-2026-G", "7891908200013", "G", "Branco", 130.00, 279.90, 239.90, 3)
                            ))
                            .build()),
                    productService.create(ProductUpsertDto.builder()
                            .name("Agasalho Comissão Técnica Marinho")
                            .categoryId(catCasualId)
                            .brand("Alcateia Oficial")
                            .description("Jaqueta esportiva de viagem em microfibra leve resistente ao vento.")
                            .featured(false)
                            .active(true)
                            .variants(List.of(
                                    variant("ECP-AGA-2026-M", "7891908300011", "M", "Azul Marinho", 170.00, 349.90, 299.90, 2),
                                    variant("ECP-AGA-2026-G", "7891908300012", "G", "Azul Marinho", 170.00, 349.90, 299.90, 2)
                            ))
                            .build()),
                    productService.create(ProductUpsertDto.builder()
                            .name("Boné Oficial Lobo Aba Curva")
                            .categoryId(catAcessoriosId)
                            .brand("Alcateia Oficial")
                            .description("Boné em sarja azul cerúleo com aplicação frontal do Lobo em relevo.")
                            .featured(true)
                            .active(true)
                            .variants(List.of(
                                    variant("ECP-BONE-2026-U", "7891908400011", "U", "Azul Cerúleo", 38.00, 89.90, 74.90, 3)
                            ))
                            .build()),
                    productService.create(ProductUpsertDto.builder()
                            .name("Copo Térmico Boca do Lobo 500ml")
                            .categoryId(catAcessoriosId)
                            .brand("Alcateia Oficial")
                            .description("Copo térmico em aço inox parede dupla com gravação oficial 1908.")
                            .featured(false)
                            .active(true)
                            .variants(List.of(
                                    variant("ECP-COPO-2026-U", "7891908500011", "U", "Azul Escuro", 48.00, 119.90, 99.90, 4)
                            ))
                            .build()),
                    productService.create(ProductUpsertDto.builder()
                            .name("Kit Infantil Manto Lobo 2026")
                            .categoryId(catInfantilFemId)
                            .brand("Alcateia Oficial")
                            .description("Conjunto infantil camisa + calção áureo-cerúleo para a nova geração.")
                            .featured(true)
                            .active(true)
                            .variants(List.of(
                                    variant("ECP-INF-2026-6", "7891908600011", "6 Anos", "Áureo-Cerúleo", 95.00, 199.90, 169.90, 2),
                                    variant("ECP-INF-2026-10", "7891908600012", "10 Anos", "Áureo-Cerúleo", 95.00, 199.90, 169.90, 2)
                            ))
                            .build()),
                    productService.create(ProductUpsertDto.builder()
                            .name("Camisa Edição Limitada 1908 (Inativa)")
                            .categoryId(catCamisasId)
                            .brand("Alcateia Histórica")
                            .description("Produto mantido inativo de exemplo para validar filtros no painel.")
                            .featured(false)
                            .active(false)
                            .variants(List.of(
                                    variant("ECP-1908-LIM-G", "7891908900011", "G", "Ouro Velho", 150.00, 319.90, 279.90, 2)
                            ))
                            .build())
            );

            Map<String, Integer> initialStockBySku = new LinkedHashMap<>();
            initialStockBySku.put("ECP-MANTO-2026-P", 8);
            initialStockBySku.put("ECP-MANTO-2026-M", 14);
            initialStockBySku.put("ECP-MANTO-2026-G", 10);
            initialStockBySku.put("ECP-MANTO-2026-GG", 5);
            initialStockBySku.put("ECP-RES-2026-P", 6);
            // ECP-RES-2026-M permanece zerado (0) para demonstrar "Esgotado" por variação na vitrine
            initialStockBySku.put("ECP-RES-2026-G", 4);
            initialStockBySku.put("ECP-AGA-2026-M", 5);
            initialStockBySku.put("ECP-AGA-2026-G", 3);
            initialStockBySku.put("ECP-BONE-2026-U", 2); // Abaixo de minStock (3) para demonstrar "Estoque baixo"
            initialStockBySku.put("ECP-COPO-2026-U", 12);
            initialStockBySku.put("ECP-INF-2026-6", 5);
            initialStockBySku.put("ECP-INF-2026-10", 4);

            seedInitialInvoiceAndKardex(initialStockBySku);
            log.info("[StoreDataSeeder] Seed concluído: {} produtos cadastrados e estoque inicial lançado via NF-e #001908.",
                    createdProducts.size());
        });
    }

    private String findOrCreateCategory(String name, String description, int sortOrder) {
        String slug = CategoryService.toSlug(name);
        return categoryRepository.findBySlug(slug)
                .map(existing -> existing.getId())
                .orElseGet(() -> categoryService.create(CategoryDto.builder()
                        .name(name)
                        .description(description)
                        .sortOrder(sortOrder)
                        .build()).getId());
    }

    private void seedInitialInvoiceAndKardex(Map<String, Integer> stockBySku) {
        StockDocument doc = StockDocument.builder()
                .docType(StockDocument.DocType.INBOUND_INVOICE)
                .status(StockDocument.Status.POSTED)
                .invoiceNumber("001908")
                .invoiceSeries("1")
                .supplierCnpj("12345678000190")
                .supplierName("Confecção Áureo-Cerúlea Ltda (Seed Inicial)")
                .notes("Nota inicial demonstrativa de estoque para testes locais")
                .totalCost(BigDecimal.ZERO)
                .postedAt(Instant.now())
                .items(new ArrayList<>())
                .build();

        BigDecimal docTotalCost = BigDecimal.ZERO;
        int lineNumber = 1;
        List<ProductVariant> variantsToCredit = new ArrayList<>();
        List<Integer> quantities = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : stockBySku.entrySet()) {
            ProductVariant variant = variantRepository.findBySkuIgnoreCase(entry.getKey()).orElse(null);
            if (variant == null || entry.getValue() <= 0) {
                continue;
            }
            BigDecimal lineCost = variant.getCostPrice().multiply(BigDecimal.valueOf(entry.getValue()));
            docTotalCost = docTotalCost.add(lineCost);

            doc.getItems().add(StockDocumentItem.builder()
                    .document(doc)
                    .lineNumber(lineNumber++)
                    .supplierProductCode(variant.getSku())
                    .eanBarcode(variant.getEanBarcode())
                    .supplierProductName(variant.getProduct().getName() + " (" + variant.getSizeLabel() + ")")
                    .quantity(entry.getValue())
                    .unitCost(variant.getCostPrice())
                    .totalCost(lineCost)
                    .variant(variant)
                    .build());

            variantsToCredit.add(variant);
            quantities.add(entry.getValue());
        }

        doc.setTotalCost(docTotalCost);
        StockDocument savedDoc = stockDocumentRepository.save(doc);

        for (int i = 0; i < variantsToCredit.size(); i++) {
            ProductVariant variant = variantsToCredit.get(i);
            int qty = quantities.get(i);
            stockLedgerService.appendMovement(
                    variant,
                    savedDoc.getId(),
                    null,
                    StockMovement.MovementType.ENTRY_INVOICE,
                    qty,
                    variant.getCostPrice(),
                    "Entrada NF-e #001908 (Seed Inicial)",
                    null,
                    "Sistema (Seed)"
            );
            variantRepository.save(variant);
        }
    }

    private VariantRequestDto variant(
            String sku,
            String ean,
            String sizeLabel,
            String colorLabel,
            double cost,
            double sale,
            double member,
            int minStock
    ) {
        return VariantRequestDto.builder()
                .sku(sku)
                .eanBarcode(ean)
                .sizeLabel(sizeLabel)
                .colorLabel(colorLabel)
                .costPrice(BigDecimal.valueOf(cost))
                .salePrice(BigDecimal.valueOf(sale))
                .memberPrice(BigDecimal.valueOf(member))
                .minStock(minStock)
                .active(true)
                .build();
    }
}
