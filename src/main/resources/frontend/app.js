const formulario = document.getElementById('formulario');
const mensaje = document.getElementById('mensaje');
const tabla = document.getElementById('reservas');

const hora = h => String(h).padStart(2, '0') + ':00';

function mostrar(texto, tipo) {
  mensaje.textContent = texto;
  mensaje.className = tipo;
}

async function cargar() {
  const respuesta = await fetch('/api/reservas');
  const reservas = await respuesta.json();
  tabla.replaceChildren(...reservas.map(fila));
}

function fila(r) {
  const tr = document.createElement('tr');
  const valores = [r.id, r.cancha, r.fecha,
    hora(r.horaInicio) + ' a ' + hora(r.horaInicio + r.duracion),
    r.total.toFixed(2), r.estado];
  for (const valor of valores) {
    const td = document.createElement('td');
    td.textContent = valor;
    tr.append(td);
  }
  const accion = document.createElement('td');
  if (r.estado === 'CONFIRMADA') {
    const boton = document.createElement('button');
    boton.textContent = 'Cancelar';
    boton.className = 'secundario';
    boton.onclick = () => cancelar(r.id);
    accion.append(boton);
  }
  tr.append(accion);
  return tr;
}

async function reservar(evento) {
  evento.preventDefault();
  await fetch('/api/reservas', {
    method: 'POST',
    body: new URLSearchParams(new FormData(formulario))
  });
  mostrar('Reserva confirmada', 'exito');
  await cargar();
}

async function cancelar(id) {
  const respuesta = await fetch('/api/reservas/' + id + '/cancelar', { method: 'POST' });
  const datos = await respuesta.json();
  if (respuesta.ok) {
    mostrar('Reserva ' + id + ' cancelada. Devolución: Bs ' + datos.devolucion.toFixed(2), 'exito');
  } else {
    mostrar(datos.error, 'error');
  }
  await cargar();
}

formulario.addEventListener('submit', reservar);
cargar();
