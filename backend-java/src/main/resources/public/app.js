// usa mismo origen (Spark sirve el front): '' → /api/*
const API = ''; 

const form   = document.getElementById('form-login');
const salida = document.getElementById('salida');
const toast  = document.getElementById('toast');

/* util: mostrar pop-up */
let toastTimer = null;
function showToast(message, type = 'ok', seconds = 3) {
  toast.textContent = message;
  toast.className = `toast ${type}`;
  // forzar reflow para reiniciar transición
  void toast.offsetWidth;
  toast.classList.add('show');
  toast.classList.remove('hide');

  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => {
    toast.classList.add('hide');
    toast.classList.remove('show');
  }, seconds * 1000);
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();

  const login    = document.getElementById('login').value.trim();
  const password = document.getElementById('password').value;

  try {
    const res = await fetch(`${API}/api/login`, {
      method: 'POST',
      headers: {'Content-Type': 'application/json'},
      body: JSON.stringify({ login, password })
    });

    // si el backend devolviera un html por error, evitamos JSON.parse fallido
    const text = await res.text();
    let data;
    try { data = JSON.parse(text); }
    catch { 
      showToast('Error inesperado del servidor', 'error', 4);
      // para debug opcional:
      // salida.hidden = false; salida.textContent = text;
      return;
    }

    // salida técnica (oculta por defecto)
    // salida.hidden = false; salida.textContent = JSON.stringify(data, null, 2);

    // mapear mensajes → toast
    if (data.exito && data.motivo === 'ok') {
      showToast('Sesión iniciada', 'ok');
      // acá más adelante podés redirigir según permisos/rol
      return;
    }
    if (!data.exito && data.motivo === 'credenciales_invalidas') {
      showToast('Usuario o contraseña incorrectos', 'error');
      return;
    }
    if (!data.exito && data.motivo === 'usuario_no_encontrado') {
      showToast('Usuario no registrado', 'warn');
      return;
    }

    // fallback: cualquier otro motivo
    showToast(data.motivo || 'No autorizado', 'warn');
  } catch (err) {
    showToast(`Error de red: ${err.message}`, 'error', 4);
  }
});
