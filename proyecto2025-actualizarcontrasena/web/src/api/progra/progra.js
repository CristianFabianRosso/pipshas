// Archivo: web/src/api/progra/progra.js
import request from '../../utils/request'

// Consulta principal
export function queryPrograTable(params) {
    return request({
        url: '/api/sys/progra/table',
        method: 'get',
        params
    })
}

// Adicionar Inscripción
export function addProgra(data) {
    return request({
        url: '/api/sys/progra/add',
        method: 'post',
        data
    })
}

// Modificar Inscripción
export function editProgra(data) {
    return request({
        url: '/api/sys/progra/edit',
        method: 'put',
        data
    })
}

// Eliminar Inscripción
export function deleteProgra(codpar, codp, codmat, gestion, ids) {
    return request({
        url: `/api/sys/progra/delete/${codpar}/${codp}/${codmat}/${gestion}/${ids}`,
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

// Obtener lista de materias-paralelos por nivel
export function getMapaByNivel() {
    return request({
        url: '/api/sys/materias/table',
        method: 'get',
        params: {
            size: 1000,
            currentPage: 1,
            status: 1
        }
    })
}

// Obtener paralelos de una materia
export function getParalelosByMateria(codmat) {
    return request({
        url: `/api/sys/materias/${codmat}/paralelos`,
        method: 'get'
    })
}

// Obtener lista de alumnos (estudiantes de personal)
export function getAlumnosList() {
    return request({
        url: '/api/sys/personal/table',
        method: 'get',
        params: {
            size: 1000,
            currentPage: 1,
            status: 1
        }
    })
}
