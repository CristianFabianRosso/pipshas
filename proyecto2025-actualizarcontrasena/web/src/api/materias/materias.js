// Archivo: web/src/api/materias/materias.js
import request from '../../utils/request'

// Consulta principal
export function queryMateriasTable(params) {
    return request({
        url: '/api/sys/materias/table',
        method: 'get',
        params
    })
}

// Adicionar Materia
export function addMateria(data) {
    return request({
        url: '/api/sys/materias/add',
        method: 'post',
        data
    })
}

// Modificar Materia
export function editMateria(data) {
    return request({
        url: '/api/sys/materias/edit',
        method: 'put',
        data
    })
}

// Eliminar Materia
export function deleteMateria(codmat) {
    return request({
        url: `/api/sys/materias/delete/${codmat}`,
        method: 'delete'
    })
}

// Habilitar/Deshabilitar Materia
export function toggleEstadoMateria(data) {
    return request({
        url: '/api/sys/materias/toggle-estado',
        method: 'put',
        data
    })
}

// Obtener paralelos de una materia
export function getParalelosByMateria(codmat) {
    return request({
        url: `/api/sys/materias/${codmat}/paralelos`,
        method: 'get'
    })
}

// Adicionar paralelo a materia
export function addParaleloToMateria(codmat, data) {
    return request({
        url: `/api/sys/materias/${codmat}/paralelos`,
        method: 'post',
        data
    })
}

// Eliminar paralelo de materia
export function deleteParaleloFromMateria(codmat, codpar, gestion) {
    return request({
        url: `/api/sys/materias/${codmat}/paralelos/${codpar}/${gestion}`,
        method: 'delete'
    })
}

// Obtener lista de niveles para select
export function getNivelesList() {
    return request({
        url: '/api/sys/niveles/table',
        method: 'get',
        params: {
            size: 100,
            currentPage: 1,
            status: 1
        }
    })
}

// Obtener lista de paralelos para select
export function getParalelosList() {
    return request({
        url: '/api/sys/paralelos/table',
        method: 'get',
        params: {
            size: 100,
            currentPage: 1,
            status: 1
        }
    })
}
