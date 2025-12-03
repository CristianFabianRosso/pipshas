// Archivo: web/src/api/niveles/niveles.js
import request from '../../utils/request'

// Consulta principal
export function queryNivelesTable(params) {
    return request({
        url: '/api/sys/niveles/table',
        method: 'get',
        params
    })
}

// Adicionar Nivel
export function addNivel(data) {
    return request({
        url: '/api/sys/niveles/add',
        method: 'post',
        data
    })
}

// Modificar Nivel
export function editNivel(data) {
    return request({
        url: '/api/sys/niveles/edit',
        method: 'put',
        data
    })
}

// Eliminar Nivel
export function deleteNivel(codn) {
    return request({
        url: `/api/sys/niveles/delete/${codn}`,
        method: 'delete'
    })
}

// Habilitar/Deshabilitar Nivel
export function toggleEstadoNivel(data) {
    return request({
        url: '/api/sys/niveles/toggle-estado',
        method: 'put',
        data
    })
}
