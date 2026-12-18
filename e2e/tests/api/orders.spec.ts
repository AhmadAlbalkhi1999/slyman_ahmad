import { test, expect } from '@playwright/test';

const STUDENT_ID = '202310784';

test.describe('Orders API', () => {

  test('POST /api/orders creates a valid order and returns 201 with expected body', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: STUDENT_ID,
        quantity: 2,
        unitPrice: 30,
      },
    });

    expect(response.status()).toBe(201);

    const body = await response.json();
    expect(body.id).toBeTruthy();
    expect(body.customerId).toBe(STUDENT_ID);
    expect(body.status).toBe('PAID');
    expect(body.total).toBe(60);
  });

  test('POST /api/orders applies 10% discount when subtotal is above 100', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: STUDENT_ID,
        quantity: 4,
        unitPrice: 30, // المجموع الفرعي 120 -> خصم 10% -> الإجمالي 108
      },
    });

    expect(response.status()).toBe(201);

    const body = await response.json();
    expect(body.id).toBeTruthy();
    expect(body.status).toBe('PAID');
    expect(body.total).toBe(108);
  });

  test('POST /api/orders rejects empty customerId with 400', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: '',
        quantity: 2,
        unitPrice: 25,
      },
    });

    expect(response.status()).toBe(400);

    const errorText = await response.text();
    expect(errorText).toContain('Customer id is required');
  });

  test('POST /api/orders rejects zero quantity with 400', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: STUDENT_ID,
        quantity: 0,
        unitPrice: 25,
      },
    });

    expect(response.status()).toBe(400);

    const errorText = await response.text();
    expect(errorText).toContain('Quantity must be positive');
  });

  test('GET /api/orders/{id} returns 404 for an unknown order id', async ({ request }) => {
    const response = await request.get('/api/orders/unknown-order-999');

    expect(response.status()).toBe(404);
  });

  test('GET /api/orders/{id} retrieves a previously created order', async ({ request }) => {
    const createResponse = await request.post('/api/orders', {
      data: {
        customerId: STUDENT_ID,
        quantity: 3,
        unitPrice: 20,
      },
    });

    expect(createResponse.status()).toBe(201);
    const createdOrder = await createResponse.json();

    const getResponse = await request.get(`/api/orders/${createdOrder.id}`);
    expect(getResponse.status()).toBe(200);

    const fetchedOrder = await getResponse.json();
    expect(fetchedOrder.id).toBe(createdOrder.id);
    expect(fetchedOrder.customerId).toBe(STUDENT_ID);
    expect(fetchedOrder.quantity).toBe(3);
    expect(fetchedOrder.unitPrice).toBe(20);
    expect(fetchedOrder.total).toBe(60);
    expect(fetchedOrder.status).toBe('PAID');
  });

});