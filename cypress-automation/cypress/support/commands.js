/**
 * Custom Cypress commands for interacting with WordPress Playground's
 * nested iframe architecture (outer shell -> remote.html -> iframe#wp).
 */

Cypress.Commands.add('waitForPlaygroundBoot', () => {
  // Wait for outer dock URL bar to become enabled after WASM PHP initialization
  cy.get('input[name="url"][role="combobox"]', { timeout: 90000 })
    .should('be.visible')
    .and('not.be.disabled');

  // Verify nested WordPress iframe receives scoped wpsandbox URL
  cy.get('iframe.playground-viewport', { timeout: 60000 })
    .its('0.contentDocument')
    .should('exist')
    .then((wrapperDoc) => {
      cy.wrap(wrapperDoc)
        .find('iframe#wp', { timeout: 60000 })
        .should(($wpFrame) => {
          const src = $wpFrame.attr('src') || '';
          expect(src).to.include('wpsandbox.wordpress.net');
        });
    });
});

Cypress.Commands.add('getWpBody', () => {
  return cy
    .get('iframe.playground-viewport', { timeout: 30000 })
    .its('0.contentDocument')
    .should('exist')
    .then((wrapperDoc) => {
      return cy
        .wrap(wrapperDoc)
        .find('iframe#wp', { timeout: 30000 })
        .its('0.contentDocument.body')
        .should('not.be.empty')
        .then(cy.wrap);
    });
});
