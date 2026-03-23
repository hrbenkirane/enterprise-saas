import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { ProductService } from './product.service';
import { Product, ProductDTO, PageResponse } from '../models/product.model';

describe('ProductService', () => {
  let service: ProductService;
  let httpMock: HttpTestingController;
  const apiUrl = 'http://localhost:9080/api/products';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        ProductService,
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(ProductService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch products with pagination', () => {
    const mockResponse: PageResponse<Product> = {
      content: [
        {
          id: 1, name: 'Product 1', description: 'Desc', sku: 'SKU-001',
          price: 10.99, quantity: 100, categoryId: 1, supplierId: 1,
        },
      ],
      totalElements: 1,
      totalPages: 1,
      currentPage: 0,
    };

    service.getProducts(0, 20).subscribe((response) => {
      expect(response.content.length).toBe(1);
      expect(response.totalElements).toBe(1);
      expect(response.content[0].name).toBe('Product 1');
    });

    const req = httpMock.expectOne(`${apiUrl}?page=0&size=20`);
    expect(req.request.method).toBe('GET');
    req.flush(mockResponse);
  });

  it('should fetch single product by id', () => {
    const mockProduct: Product = {
      id: 1, name: 'Product 1', description: 'Desc', sku: 'SKU-001',
      price: 10.99, quantity: 100, categoryId: 1, supplierId: 1,
    };

    service.getProduct(1).subscribe((product) => {
      expect(product.id).toBe(1);
      expect(product.name).toBe('Product 1');
    });

    const req = httpMock.expectOne(`${apiUrl}/1`);
    expect(req.request.method).toBe('GET');
    req.flush(mockProduct);
  });

  it('should create a product', () => {
    const productDTO: ProductDTO = {
      name: 'New Product', description: 'New desc', sku: 'NEW-001',
      price: 25.99, quantity: 50, categoryId: 1, supplierId: 1,
    };

    service.createProduct(productDTO).subscribe((product) => {
      expect(product.name).toBe('New Product');
    });

    const req = httpMock.expectOne(apiUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(productDTO);
    req.flush({ id: 2, ...productDTO });
  });

  it('should update a product', () => {
    const productDTO: ProductDTO = {
      name: 'Updated Product', description: 'Updated desc', sku: 'UPD-001',
      price: 35.99, quantity: 75, categoryId: 2, supplierId: 2,
    };

    service.updateProduct(1, productDTO).subscribe((product) => {
      expect(product.name).toBe('Updated Product');
    });

    const req = httpMock.expectOne(`${apiUrl}/1`);
    expect(req.request.method).toBe('PUT');
    req.flush({ id: 1, ...productDTO });
  });

  it('should delete a product', () => {
    service.deleteProduct(1).subscribe();

    const req = httpMock.expectOne(`${apiUrl}/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('should search products by name', () => {
    service.searchProducts('widget').subscribe((products) => {
      expect(products.length).toBe(1);
    });

    const req = httpMock.expectOne(`${apiUrl}/search?name=widget`);
    expect(req.request.method).toBe('GET');
    req.flush([{ id: 1, name: 'Widget A', description: '', sku: 'W-001', price: 10, quantity: 5, categoryId: 1, supplierId: 1 }]);
  });

  it('should import products', () => {
    const products: ProductDTO[] = [
      { name: 'Import 1', description: 'Desc', sku: 'IMP-001', price: 10, quantity: 5, categoryId: 1, supplierId: 1 },
    ];

    service.importProducts(products).subscribe((result) => {
      expect(result.length).toBe(1);
    });

    const req = httpMock.expectOne(`${apiUrl}/import`);
    expect(req.request.method).toBe('POST');
    req.flush([{ id: 10, ...products[0] }]);
  });

  it('should export products', () => {
    service.exportProducts().subscribe((products) => {
      expect(products.length).toBe(2);
    });

    const req = httpMock.expectOne(`${apiUrl}/export`);
    expect(req.request.method).toBe('GET');
    req.flush([
      { id: 1, name: 'P1', description: '', sku: 'S1', price: 10, quantity: 5, categoryId: 1, supplierId: 1 },
      { id: 2, name: 'P2', description: '', sku: 'S2', price: 20, quantity: 10, categoryId: 1, supplierId: 1 },
    ]);
  });
});
