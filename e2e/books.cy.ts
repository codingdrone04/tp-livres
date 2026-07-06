// Tests end-to-end Cypress pour le front Angular de gestion de livres.
// À copier dans le dossier cypress/e2e du projet Angular fourni par le formateur.
// Adapter les sélecteurs (input#title, input#author, button#send, ...) au HTML réel du front.

describe('Books management', () => {
    const baseUrl = 'http://localhost:4200';

    it('creates a book and sees it in the list', () => {
        const title = `Candide ${Date.now()}`;

        cy.visit(baseUrl);

        cy.contains('Create').click();
        cy.url().should('eq', `${baseUrl}/create`);

        cy.get('input#title').type(title);
        cy.get('input#author').type('Voltaire');
        cy.get('button#send').click();

        cy.visit(baseUrl);
        cy.contains(title);
        cy.contains('Voltaire');
    });

    it('cannot create a book with empty fields', () => {
        cy.visit(`${baseUrl}/create`);

        cy.get('button#send').click();

        // Le livre ne doit pas être créé : on reste sur le formulaire
        cy.url().should('eq', `${baseUrl}/create`);

        cy.visit(baseUrl);
        cy.get('li').should('not.contain', 'undefined');
    });
});
