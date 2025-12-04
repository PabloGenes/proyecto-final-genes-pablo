const apiBase = '';
let categorias = [];
let productos = [];
let pedidos = [];
let carrito = [];

document.addEventListener('DOMContentLoaded', () => {
  prepararMenu();
  configurarEventos();
  cargarDatosIniciales();
});

function prepararMenu() {
  const botones = document.querySelectorAll('.boton-menu');
  const mostrar = (id) => {
    document.querySelectorAll('.seccion').forEach(sec => sec.classList.toggle('activa', sec.id === id));
    botones.forEach(b => b.classList.toggle('activo', b.dataset.seccion === id));
  };
  botones.forEach(boton => {
    boton.addEventListener('click', () => mostrar(boton.dataset.seccion));
  });
  const activo = document.querySelector('.boton-menu.activo');
  mostrar(activo ? activo.dataset.seccion : 'explorar');
}

function configurarEventos() {
  const filtroProductos = document.getElementById('filtroProductos');
  filtroProductos.addEventListener('submit', evento => {
    evento.preventDefault();
    cargarProductos();
  });

  document.getElementById('limpiarFiltroProductos').addEventListener('click', () => {
    document.getElementById('filtroNombre').value = '';
    document.getElementById('filtroCategoria').value = '';
    cargarProductos();
  });

  document.getElementById('refrescarProductos').addEventListener('click', cargarProductos);

  document.getElementById('formProducto').addEventListener('submit', evento => {
    evento.preventDefault();
    guardarProducto();
  });

  document.getElementById('cancelarEdicionProducto').addEventListener('click', () => {
    limpiarFormularioProducto();
  });

  document.getElementById('refrescarCategorias').addEventListener('click', cargarCategorias);

  document.getElementById('formCategoria').addEventListener('submit', evento => {
    evento.preventDefault();
    guardarCategoria();
  });

  document.getElementById('cancelarEdicionCategoria').addEventListener('click', limpiarFormularioCategoria);

  document.getElementById('limpiarCarrito').addEventListener('click', limpiarCarrito);
  document.getElementById('confirmarPedido').addEventListener('click', confirmarPedido);

  document.getElementById('refrescarPedidos').addEventListener('click', cargarPedidos);
  document.getElementById('filtroEstadoPedido').addEventListener('change', cargarPedidos);
  document.getElementById('buscarHistorial').addEventListener('click', buscarHistorial);
}

async function cargarDatosIniciales() {
  await Promise.all([cargarCategorias(), cargarProductos(), cargarPedidos()]);
  actualizarResumen();
  revisarStockBajo();
}

async function cargarCategorias() {
  try {
    const respuesta = await fetch(`${apiBase}/api/categorias`);
    categorias = await manejarRespuesta(respuesta);
    cargarTablaCategorias();
    poblarSelectCategorias();
  } catch (error) {
    mostrarAlerta(error.message, 'error');
  }
}

function cargarTablaCategorias() {
  const cuerpo = document.querySelector('#tablaCategorias tbody');
  cuerpo.innerHTML = '';
  categorias.forEach(categoria => {
    const fila = document.createElement('tr');
    fila.innerHTML = `
      <td>${categoria.id}</td>
      <td>${categoria.nombre}</td>
      <td>${categoria.descripcion || ''}</td>
      <td class="acciones-tabla">
        <button class="boton boton-plano boton-pequeno" data-accion="editar-categoria" data-id="${categoria.id}">Editar</button>
        <button class="boton boton-plano boton-pequeno" data-accion="borrar-categoria" data-id="${categoria.id}">Eliminar</button>
      </td>
    `;
    cuerpo.appendChild(fila);
  });

  cuerpo.querySelectorAll('button[data-accion="editar-categoria"]').forEach(boton => {
    boton.addEventListener('click', () => {
      const categoria = categorias.find(cat => cat.id === Number(boton.dataset.id));
      if (categoria) {
        document.getElementById('categoriaId').value = categoria.id;
        document.getElementById('categoriaNombre').value = categoria.nombre;
        document.getElementById('categoriaDescripcion').value = categoria.descripcion || '';
      }
    });
  });

  cuerpo.querySelectorAll('button[data-accion="borrar-categoria"]').forEach(boton => {
    boton.addEventListener('click', () => eliminarCategoria(boton.dataset.id));
  });
}

function poblarSelectCategorias() {
  const selectCategoria = document.getElementById('productoCategoria');
  const filtroCategoria = document.getElementById('filtroCategoria');
  selectCategoria.innerHTML = '';
  filtroCategoria.innerHTML = '<option value="">Todas las categorías</option>';
  categorias.forEach(cat => {
    const opcion = document.createElement('option');
    opcion.value = cat.id;
    opcion.textContent = cat.nombre;
    selectCategoria.appendChild(opcion);
    const opcionFiltro = document.createElement('option');
    opcionFiltro.value = cat.id;
    opcionFiltro.textContent = cat.nombre;
    filtroCategoria.appendChild(opcionFiltro);
  });
}

async function guardarCategoria() {
  const id = document.getElementById('categoriaId').value;
  const nombre = document.getElementById('categoriaNombre').value.trim();
  const descripcion = document.getElementById('categoriaDescripcion').value.trim();
  if (!nombre) {
    mostrarAlerta('El nombre de la categoría es obligatorio', 'error');
    return;
  }

  const payload = { nombre, descripcion };
  const metodo = id ? 'PUT' : 'POST';
  const url = id ? `${apiBase}/api/categorias/${id}` : `${apiBase}/api/categorias`;

  try {
    const respuesta = await fetch(url, {
      method: metodo,
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    await manejarRespuesta(respuesta);
    mostrarAlerta('Categoría guardada', 'exito');
    limpiarFormularioCategoria();
    await cargarCategorias();
  } catch (error) {
    mostrarAlerta(error.message, 'error');
  }
}

async function eliminarCategoria(id) {
  try {
    const respuesta = await fetch(`${apiBase}/api/categorias/${id}`, { method: 'DELETE' });
    await manejarRespuesta(respuesta);
    mostrarAlerta('Categoría eliminada', 'info');
    await cargarCategorias();
  } catch (error) {
    mostrarAlerta(error.message, 'error');
  }
}

function limpiarFormularioCategoria() {
  document.getElementById('formCategoria').reset();
  document.getElementById('categoriaId').value = '';
}

async function cargarProductos() {
  const nombre = document.getElementById('filtroNombre').value.trim();
  const categoriaId = document.getElementById('filtroCategoria').value;
  const parametros = new URLSearchParams();
  if (nombre) parametros.append('nombre', nombre);
  if (categoriaId) parametros.append('categoriaId', categoriaId);

  try {
    const respuesta = await fetch(`${apiBase}/api/productos${parametros.toString() ? `?${parametros.toString()}` : ''}`);
    productos = await manejarRespuesta(respuesta);
    cargarTablaProductos();
    actualizarResumen();
    revisarStockBajo();
  } catch (error) {
    mostrarAlerta(error.message, 'error');
  }
}

function cargarTablaProductos() {
  const cuerpo = document.querySelector('#tablaProductos tbody');
  cuerpo.innerHTML = '';
  productos.forEach(producto => {
    const fila = document.createElement('tr');
    fila.innerHTML = `
      <td>${producto.nombre}</td>
      <td>${producto.marca}</td>
      <td>$${producto.precio.toFixed(2)}</td>
      <td><span class="badge">${producto.stock}</span></td>
      <td>${producto.categoria ? producto.categoria.nombre : ''}</td>
      <td>
        <div class="acciones-tabla">
          <input type="number" min="1" value="1" class="boton-pequeno" style="width:70px;" data-cantidad="${producto.id}">
          <button class="boton boton-primario boton-pequeno" data-accion="sumar-carrito" data-id="${producto.id}">Agregar</button>
        </div>
      </td>
      <td class="acciones-tabla">
        <button class="boton boton-plano boton-pequeno" data-accion="editar-producto" data-id="${producto.id}">Editar</button>
        <button class="boton boton-plano boton-pequeno" data-accion="borrar-producto" data-id="${producto.id}">Eliminar</button>
      </td>
    `;
    cuerpo.appendChild(fila);
  });

  cuerpo.querySelectorAll('button[data-accion="editar-producto"]').forEach(boton => {
    boton.addEventListener('click', () => seleccionarProducto(boton.dataset.id));
  });

  cuerpo.querySelectorAll('button[data-accion="borrar-producto"]').forEach(boton => {
    boton.addEventListener('click', () => eliminarProducto(boton.dataset.id));
  });

  cuerpo.querySelectorAll('button[data-accion="sumar-carrito"]').forEach(boton => {
    boton.addEventListener('click', () => {
      const inputCantidad = cuerpo.querySelector(`input[data-cantidad="${boton.dataset.id}"]`);
      const cantidad = inputCantidad ? parseInt(inputCantidad.value, 10) : 1;
      agregarLineaRapida(Number(boton.dataset.id), Number.isNaN(cantidad) || cantidad <= 0 ? 1 : cantidad);
    });
  });
}

function seleccionarProducto(id) {
  const producto = productos.find(prod => prod.id === Number(id));
  if (!producto) return;
  document.getElementById('productoId').value = producto.id;
  document.getElementById('productoNombre').value = producto.nombre;
  document.getElementById('productoMarca').value = producto.marca;
  document.getElementById('productoModelo').value = producto.modelo;
  document.getElementById('productoDescripcion').value = producto.descripcion || '';
  document.getElementById('productoCategoria').value = producto.categoria ? producto.categoria.id : '';
  document.getElementById('productoPrecio').value = producto.precio;
  document.getElementById('productoStock').value = producto.stock;
  document.getElementById('productoImagen').value = producto.imagenUrl || '';
  document.getElementById('productoGarantia').value = producto.garantiaMeses || '';
  const formulario = document.getElementById('formProducto');
  if (formulario) {
    formulario.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}

async function guardarProducto() {
  const id = document.getElementById('productoId').value;
  const nombre = document.getElementById('productoNombre').value.trim();
  const marca = document.getElementById('productoMarca').value.trim();
  const modelo = document.getElementById('productoModelo').value.trim();
  const descripcion = document.getElementById('productoDescripcion').value.trim();
  const categoriaId = document.getElementById('productoCategoria').value;
  const precio = parseFloat(document.getElementById('productoPrecio').value);
  const stock = parseInt(document.getElementById('productoStock').value, 10);
  const imagenUrl = document.getElementById('productoImagen').value.trim();
  const garantiaTexto = document.getElementById('productoGarantia').value;
  const garantiaMeses = garantiaTexto ? parseInt(garantiaTexto, 10) : null;

  if (!nombre || !marca || !modelo || !categoriaId || Number.isNaN(precio) || Number.isNaN(stock)) {
    mostrarAlerta('Faltan completar datos obligatorios', 'error');
    return;
  }

  const payload = {
    nombre,
    descripcion,
    marca,
    modelo,
    categoriaId: Number(categoriaId),
    precio,
    stock,
    imagenUrl,
    garantiaMeses
  };

  const metodo = id ? 'PUT' : 'POST';
  const url = id ? `${apiBase}/api/productos/${id}` : `${apiBase}/api/productos`;

  try {
    const respuesta = await fetch(url, {
      method: metodo,
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    await manejarRespuesta(respuesta);
    mostrarAlerta('Producto guardado', 'exito');
    limpiarFormularioProducto();
    await cargarProductos();
  } catch (error) {
    mostrarAlerta(error.message, 'error');
  }
}

async function eliminarProducto(id) {
  try {
    const respuesta = await fetch(`${apiBase}/api/productos/${id}`, { method: 'DELETE' });
    await manejarRespuesta(respuesta);
    mostrarAlerta('Producto eliminado', 'info');
    await cargarProductos();
  } catch (error) {
    mostrarAlerta(error.message, 'error');
  }
}

function limpiarFormularioProducto() {
  document.getElementById('formProducto').reset();
  document.getElementById('productoId').value = '';
}

function agregarLineaRapida(productoId, cantidad = 1) {
  const producto = productos.find(p => p.id === productoId);
  if (!producto) {
    mostrarAlerta('Producto no encontrado', 'error');
    return;
  }
  if (cantidad <= 0) cantidad = 1;
  const existente = carrito.find(linea => linea.productoId === productoId);
  if (existente) {
    existente.cantidad += cantidad;
  } else {
    carrito.push({ productoId, cantidad });
  }
  renderizarCarrito();
}

function renderizarCarrito() {
  const lista = document.getElementById('listaCarrito');
  lista.innerHTML = '';
  let total = 0;

  carrito.forEach(linea => {
    const producto = productos.find(p => p.id === linea.productoId);
    const subtotal = producto ? producto.precio * linea.cantidad : 0;
    total += subtotal;
    const item = document.createElement('div');
    item.className = 'item-linea';
    item.innerHTML = `
      <div>
        <div class="resaltado">${producto ? producto.nombre : 'Producto'}</div>
        <div class="subtitulo">${linea.cantidad} x $${producto ? producto.precio.toFixed(2) : '0.00'}</div>
      </div>
      <div class="acciones-tabla">
        <span class="precio">$${subtotal.toFixed(2)}</span>
        <button class="boton boton-plano boton-pequeno" data-id="${linea.productoId}">Quitar</button>
      </div>
    `;
    lista.appendChild(item);
  });

  lista.querySelectorAll('button').forEach(boton => {
    boton.addEventListener('click', () => quitarLinea(Number(boton.dataset.id)));
  });

  document.getElementById('totalCarrito').textContent = `$${total.toFixed(2)}`;
}

function quitarLinea(id) {
  carrito = carrito.filter(linea => linea.productoId !== id);
  renderizarCarrito();
}

function limpiarCarrito() {
  carrito = [];
  renderizarCarrito();
}

async function confirmarPedido() {
  if (carrito.length === 0) {
    mostrarAlerta('Agrega productos al carrito', 'error');
    return;
  }
  const clienteDni = document.getElementById('clienteDni').value.trim();
  const clienteNombre = document.getElementById('clienteNombre').value.trim();
  const clienteCorreo = document.getElementById('clienteCorreo').value.trim();
  const clienteTelefono = document.getElementById('clienteTelefono').value.trim();

  if (!clienteDni || !clienteNombre || !clienteCorreo || !clienteTelefono) {
    mostrarAlerta('Completa los datos del cliente', 'error');
    return;
  }

  const payload = {
    clienteDni,
    clienteNombre,
    clienteCorreo,
    clienteTelefono,
    lineas: carrito.map(linea => ({
      productoId: linea.productoId,
      cantidad: linea.cantidad
    }))
  };

  try {
    const respuesta = await fetch(`${apiBase}/api/pedidos`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    const pedido = await manejarRespuesta(respuesta);
    mostrarAlerta(`Pedido ${pedido.id} generado`, 'exito');
    document.getElementById('formPedido').reset();
    limpiarCarrito();
    await cargarProductos();
    await cargarPedidos();
  } catch (error) {
    mostrarAlerta(error.message, 'error');
  }
}

function revisarStockBajo() {
  const contenedor = document.getElementById('alertasStock');
  if (!contenedor) return;
  contenedor.innerHTML = '';
  const bajos = productos.filter(p => p.stock <= 3);
  if (bajos.length === 0) {
    const item = document.createElement('div');
    item.className = 'subtitulo';
    item.textContent = 'Stock saludable en todos los productos';
    contenedor.appendChild(item);
    return;
  }
  bajos.forEach(prod => {
    const item = document.createElement('div');
    item.className = 'item-linea';
    item.innerHTML = `<div>${prod.nombre}</div><div class="badge">Stock ${prod.stock}</div>`;
    contenedor.appendChild(item);
  });
}

async function cargarPedidos() {
  const estado = document.getElementById('filtroEstadoPedido').value;
  const parametros = estado ? `?estado=${estado}` : '';
  try {
    const respuesta = await fetch(`${apiBase}/api/pedidos${parametros}`);
    pedidos = await manejarRespuesta(respuesta);
    cargarTablaPedidos(pedidos);
    actualizarResumen();
    actualizarMiniEstados();
  } catch (error) {
    mostrarAlerta(error.message, 'error');
  }
}

function cargarTablaPedidos(lista) {
  const cuerpo = document.querySelector('#tablaPedidos tbody');
  cuerpo.innerHTML = '';
  lista.forEach(pedido => {
    const fila = document.createElement('tr');
    fila.innerHTML = `
      <td>${pedido.clienteNombre}</td>
      <td>${pedido.fechaCreacion ? formatearFecha(pedido.fechaCreacion) : ''}</td>
      <td><span class="estado ${pedido.estado.toLowerCase()}">${pedido.estado.toLowerCase()}</span></td>
      <td>$${Number(pedido.total || 0).toFixed(2)}</td>
      <td class="acciones-tabla">
        <button class="boton boton-plano boton-pequeno" data-accion="detalle-pedido" data-id="${pedido.id}">Detalle</button>
        <select data-accion="estado-pedido" data-id="${pedido.id}">
          ${opcionesEstado(pedido.estado)}
        </select>
      </td>
    `;
    cuerpo.appendChild(fila);
  });

  cuerpo.querySelectorAll('button[data-accion="detalle-pedido"]').forEach(boton => {
    boton.addEventListener('click', () => {
      const pedido = pedidos.find(p => p.id === Number(boton.dataset.id));
      if (pedido) mostrarDetallePedido(pedido);
    });
  });

  cuerpo.querySelectorAll('select[data-accion="estado-pedido"]').forEach(select => {
    select.addEventListener('change', () => actualizarEstadoPedido(select.dataset.id, select.value));
  });
}

function opcionesEstado(actual) {
  return ['PENDIENTE', 'CONFIRMADO', 'ENVIADO', 'ENTREGADO', 'CANCELADO']
      .map(estado => `<option value="${estado}" ${estado === actual ? 'selected' : ''}>${estado}</option>`)
      .join('');
}

function mostrarDetallePedido(pedido) {
  const contenedor = document.getElementById('detallePedido');
  contenedor.innerHTML = '';
  if (!pedido.lineas || pedido.lineas.length === 0) {
    contenedor.textContent = 'Pedido sin líneas';
    return;
  }
  pedido.lineas.forEach(linea => {
    const item = document.createElement('div');
    item.className = 'item-linea';
    item.innerHTML = `
      <div>
        <div class="resaltado">${linea.producto ? linea.producto.nombre : ''}</div>
        <div class="subtitulo">${linea.cantidad} x $${linea.precioUnitario.toFixed(2)}</div>
      </div>
      <div class="precio">$${linea.subtotal ? linea.subtotal.toFixed(2) : (linea.cantidad * linea.precioUnitario).toFixed(2)}</div>
    `;
    contenedor.appendChild(item);
  });
}

async function actualizarEstadoPedido(id, estado) {
  try {
    const respuesta = await fetch(`${apiBase}/api/pedidos/${id}/estado`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ estado })
    });
    await manejarRespuesta(respuesta);
    mostrarAlerta('Estado actualizado', 'exito');
    await cargarPedidos();
    await cargarProductos();
  } catch (error) {
    mostrarAlerta(error.message, 'error');
  }
}

async function buscarHistorial() {
  const clienteDni = document.getElementById('historialClienteId').value.trim();
  if (!clienteDni) {
    mostrarAlerta('Ingresa un DNI de cliente', 'error');
    return;
  }
  try {
    const respuesta = await fetch(`${apiBase}/api/usuarios/${clienteDni}/pedidos`);
    const historial = await manejarRespuesta(respuesta);
    cargarHistorial(historial);
  } catch (error) {
    mostrarAlerta(error.message, 'error');
  }
}

function cargarHistorial(lista) {
  const cuerpo = document.querySelector('#tablaHistorial tbody');
  cuerpo.innerHTML = '';
  lista.forEach(pedido => {
    const fila = document.createElement('tr');
    fila.innerHTML = `
      <td>${pedido.fechaCreacion ? formatearFecha(pedido.fechaCreacion) : ''}</td>
      <td><span class="estado ${pedido.estado.toLowerCase()}">${pedido.estado.toLowerCase()}</span></td>
      <td>$${Number(pedido.total || 0).toFixed(2)}</td>
    `;
    cuerpo.appendChild(fila);
  });
}

function actualizarResumen() {
  const totalProductos = productos.length;
  const stockTotal = productos.reduce((sum, p) => sum + p.stock, 0);
  const pendientes = pedidos.filter(p => p.estado === 'PENDIENTE').length;
  const ingresos = pedidos.reduce((sum, p) => sum + (p.total || 0), 0);

  const asignar = (id, valor) => {
    const elemento = document.getElementById(id);
    if (elemento) elemento.textContent = valor;
  };

  asignar('datoProductos', totalProductos);
  asignar('datoStock', stockTotal);
  asignar('datoPendientes', pendientes);
  asignar('datoIngresos', `$${ingresos.toFixed(2)}`);
}

function actualizarMiniEstados() {
  const pendientes = pedidos.filter(p => p.estado === 'PENDIENTE').length;
  const enviados = pedidos.filter(p => p.estado === 'ENVIADO').length;
  const entregados = pedidos.filter(p => p.estado === 'ENTREGADO').length;
  const cancelados = pedidos.filter(p => p.estado === 'CANCELADO').length;
  const asignar = (id, valor) => {
    const elemento = document.getElementById(id);
    if (elemento) elemento.textContent = valor;
  };
  asignar('miniPendientes', pendientes);
  asignar('miniEnviados', enviados);
  asignar('miniEntregados', entregados);
  asignar('miniCancelados', cancelados);
}

function formatearFecha(texto) {
  const fecha = new Date(texto);
  return fecha.toLocaleString('es-AR', { dateStyle: 'short', timeStyle: 'short' });
}

async function manejarRespuesta(respuesta) {
  if (!respuesta.ok) {
    const texto = await respuesta.text();
    let mensaje = texto;
    try {
      const data = JSON.parse(texto);
      mensaje = data.mensaje || data.message || texto;
    } catch (ignored) {
      mensaje = texto;
    }
    throw new Error(mensaje || 'Error en la operación');
  }
  if (respuesta.status === 204) return null;
  return respuesta.json();
}

let temporizadorAlerta;
function mostrarAlerta(texto, tipo = 'info') {
  const alerta = document.getElementById('alerta');
  alerta.textContent = texto;
  alerta.className = `alerta visible ${tipo}`;
  clearTimeout(temporizadorAlerta);
  temporizadorAlerta = setTimeout(() => {
    alerta.classList.remove('visible');
  }, 3000);
}
