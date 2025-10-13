// const API = 'http://localhost:5050';
const API = ''; // ahora usa el mismo origen (Spark)

const form = document.getElementById('form-login');
const salida = document.getElementById('salida');

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const login = document.getElementById('login').value.trim();
  const password = document.getElementById('password').value;

  salida.textContent = 'Enviando...';

  try {
    const res = await fetch(`${API}/api/login`, {
      method: 'POST',
      headers: {'Content-Type': 'application/json'},
      body: JSON.stringify({ login, password })
    });

    const data = await res.json();
    salida.textContent = JSON.stringify(data, null, 2);

    if (data.exito && data.motivo === 'primer_seteo') {
      alert('Contraseña inicial configurada. ¡Volvé a iniciar sesión!');
    }
  } catch (err) {
    salida.textContent = `Error de red: ${err.message}`;
  }
});
