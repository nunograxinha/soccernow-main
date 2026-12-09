const sidebar = document.querySelector('.sidebar');
const sidebarToggle = document.querySelector('.sidebar-toggle');

if (sidebar && sidebarToggle) {
  const isCompactLayout = window.matchMedia('(max-width: 960px)');

  const setMenuOpen = (open) => {
    sidebar.classList.toggle('menu-open', open);
    sidebarToggle.setAttribute('aria-expanded', String(open));
    sidebarToggle.setAttribute(
      'aria-label',
      open ? 'Close navigation menu' : 'Open navigation menu'
    );
  };

  sidebarToggle.addEventListener('click', () => {
    setMenuOpen(!sidebar.classList.contains('menu-open'));
  });

  sidebar.querySelectorAll('.nav-link').forEach((link) => {
    link.addEventListener('click', () => {
      if (isCompactLayout.matches) setMenuOpen(false);
    });
  });

  document.addEventListener('click', (event) => {
    if (
      isCompactLayout.matches &&
      sidebar.classList.contains('menu-open') &&
      !sidebar.contains(event.target)
    ) {
      setMenuOpen(false);
    }
  });

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && sidebar.classList.contains('menu-open')) {
      setMenuOpen(false);
      sidebarToggle.focus();
    }
  });

  window.addEventListener('resize', () => {
    if (!isCompactLayout.matches) setMenuOpen(false);
  });
}
