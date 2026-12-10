/**
 * Cypress End-to-End Test Scenario (Deliverable 2)
 * Scenario: Boot wp-admin Dashboard, create a Quick Draft post using the Dashboard
 * Quick Draft widget, and verify the draft persists in All Posts.
 */

describe('WordPress Playground CMS - Cypress E2E Workflow', () => {
  it('TC_CY_01: Boots wp-admin Dashboard, creates a Quick Draft post, and verifies it in All Posts', () => {
    const draftTitle = `Cypress E2E Draft ${Date.now()}`;
    const draftContent = 'Created using Cypress automated E2E test inside WordPress Playground.';

    // Step 1: Launch WordPress Playground directly into wp-admin
    cy.visit('/?url=/wp-admin/');
    cy.waitForPlaygroundBoot();

    // Step 2: Verify Dashboard and fill Quick Draft widget inside nested iframe#wp
    cy.getWpBody().within(() => {
      cy.get('div.wrap h1', { timeout: 30000 }).should('contain.text', 'Dashboard');
      cy.get('#wp-admin-bar-my-account').should('contain.text', 'admin');

      cy.get('#quick-press #title').should('be.visible').clear().type(draftTitle);
      cy.get('#quick-press #content').should('be.visible').clear().type(draftContent);
      cy.get('#quick-press #save-post').should('be.enabled').click();
    });

    // Step 3: Verify Quick Draft appears under Your Recent Drafts
    cy.getWpBody().within(() => {
      cy.get('.drafts', { timeout: 30000 }).should('contain.text', draftTitle);
    });

    // Step 4: Navigate to All Posts via outer Playground dock URL bar
    cy.get('input[name="url"][role="combobox"]')
      .clear()
      .type('/wp-admin/edit.php{enter}');

    cy.get('input[name="url"][role="combobox"]', { timeout: 30000 })
      .should('have.value', '/wp-admin/edit.php');

    // Step 5: Verify the created draft appears in the All Posts table
    cy.getWpBody().within(() => {
      cy.get('h1.wp-heading-inline', { timeout: 30000 }).should('contain.text', 'Posts');
      cy.get('#the-list', { timeout: 30000 }).should('contain.text', draftTitle);
    });

    cy.screenshot('TC_CY_01_Quick_Draft_Verified');
  });
});
