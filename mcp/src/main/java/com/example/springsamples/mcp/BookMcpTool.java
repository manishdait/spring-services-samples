package com.example.springsamples.mcp;

import static com.openelements.spring.base.mcp.McpTools.*;

import com.openelements.spring.base.mcp.McpToolProvider;
import com.openelements.spring.base.mcp.McpToolSupport;
import io.modelcontextprotocol.server.McpServerFeatures;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * MCP tools for the mock book catalog.
 *
 * <p>Registered as a Spring bean, so the MCP module picks up its tools automatically and offers
 * them at {@code /mcp}. Each tool reads its data from {@link BookService}.
 *
 * <ul>
 *   <li>{@code getAllBooks} – every book in the catalog
 *   <li>{@code getBooksByYear} – books published in a given year
 *   <li>{@code getBookById} – one book by its id
 * </ul>
 */
@Component
public class BookMcpTool implements McpToolProvider {
  private final McpToolSupport mcpToolSupport;
  private final BookService bookService;

  public BookMcpTool(McpToolSupport mcpToolSupport, BookService bookService) {
    this.mcpToolSupport = mcpToolSupport;
    this.bookService = bookService;
  }

  @Override
  public List<McpServerFeatures.SyncToolSpecification> toolSpecifications() {
    return List.of(getAllBooks(), getBooksByYear(), getBookById());
  }

  /** Tool without arguments: lists the whole catalog. */
  public McpServerFeatures.SyncToolSpecification getAllBooks() {
    return mcpToolSupport.spec(
        tool("getAllBooks", "Get all the available Books", paginationProps(), List.of()),
        args ->
            mcpToolSupport.paginate(
                bookService.findAll(), integer(args, "page"), integer(args, "size")));
  }

  /** Tool with a required integer argument. */
  private McpServerFeatures.SyncToolSpecification getBooksByYear() {
    var props = new HashMap<String, Object>();
    props.put("year", prop("integer", "The year for which the book to be find, eg.1999"));

    return mcpToolSupport.spec(
        tool("getBooksByYear", "Get books by year", props, List.of("year")),
        args -> {
          var books = bookService.findByYear(integer(args, "year"));
          return Map.of("year", integer(args, "year"), "books", books);
        });
  }

  /** Tool with a required string argument; an unknown id becomes a "not found" error. */
  private McpServerFeatures.SyncToolSpecification getBookById() {
    var props = new HashMap<String, Object>();
    props.put("id", prop("string", "The id of book to be find, eg.B01"));

    return mcpToolSupport.spec(
        tool("getBookById", "Get books by id", props, List.of("id")),
        args -> bookService.findById(string(args, "id")));
  }
}
