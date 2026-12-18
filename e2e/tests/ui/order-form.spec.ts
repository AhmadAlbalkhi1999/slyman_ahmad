import { test, expect } from '@playwright/test';

const STUDENT_ID = '202310784';

test.describe('Order Form UI', () => {

  test('user places a valid order and sees PAID confirmation', async ({ page }) => {
    await page.goto('/');

    await page.getByLabel('Customer ID').fill(STUDENT_ID);
    await page.getByLabel('Quantity').fill('2');
    await page.getByLabel('Unit price').fill('30');
    await page.getByRole('button', { name: 'Place order' }).click();

    const confirmation = page.getByText(/Order PAID/);
    await expect(confirmation).toBeVisible();
    await expect(confirmation).toContainText('PAID');
    await expect(confirmation).toContainText('60');
  });

  test('user enters an invalid quantity and sees an error message', async ({ page }) => {
    await page.goto('/');

    await page.getByLabel('Customer ID').fill(STUDENT_ID);
    await page.getByLabel('Quantity').fill('0');
    await page.getByLabel('Unit price').fill('30');
    await page.getByRole('button', { name: 'Place order' }).click();

    const errorMessage = page.getByText('Request rejected');
    await expect(errorMessage).toBeVisible();
    await expect(errorMessage).toContainText('Quantity must be positive');
  });

});