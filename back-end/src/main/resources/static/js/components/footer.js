// footer.js - Reusable footer component displayed at the bottom of all clinic pages

// This function builds the standardized clinic footer with brand logo, copyright, and helpful links
function renderFooter() {

  // We find the designated placeholder box on the page where the footer should live
  const footer = document.getElementById("footer");

  // If the page doesn't have a footer container, safely exit to avoid errors
  if (!footer) {
    return;
  }

  // Inject the entire footer structure including logo, copyright notice, and 3-column navigation links
  footer.innerHTML = `
    <footer class="footer">
      <div class="footer-container">
        <div class="footer-logo">
          <img src="../assets/images/logo/logo.png" onerror="this.onerror=null;this.src='./assets/images/logo/logo.png';" alt="Hospital CMS Logo">
          <p>© Copyright 2025. All Rights Reserved by Hospital CMS.</p>
        </div>
        <div class="footer-links">
          <div class="footer-column">
            <h4>Company</h4>
            <a href="#">About</a>
            <a href="#">Careers</a>
            <a href="#">Press</a>
          </div>
          <div class="footer-column">
            <h4>Support</h4>
            <a href="#">Account</a>
            <a href="#">Help Center</a>
            <a href="#">Contact Us</a>
          </div>
          <div class="footer-column">
            <h4>Legals</h4>
            <a href="#">Terms & Conditions</a>
            <a href="#">Privacy Policy</a>
            <a href="#">Licensing</a>
          </div>
        </div>
      </div>
    </footer>
  `;
}

// Make the renderFooter function accessible globally across the entire project
window.renderFooter = renderFooter;

// Automatically run the function so the footer renders as soon as this script file is loaded
renderFooter();
