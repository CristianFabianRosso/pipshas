package taller1.grupo.vueadmin.system.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import taller1.grupo.vueadmin.common.exception.BadRequestException;
import taller1.grupo.vueadmin.system.academico.Materia;
import taller1.grupo.vueadmin.system.academico.Mapa;
import taller1.grupo.vueadmin.system.entity.dto.MateriaDto;
import taller1.grupo.vueadmin.system.entity.dto.MateriaDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryMateriaDto;
import taller1.grupo.vueadmin.system.entity.dto.MapaDto;
import taller1.grupo.vueadmin.system.mapper.MateriasMapper;
import taller1.grupo.vueadmin.system.mapper.MapaMapper;
import taller1.grupo.vueadmin.system.service.MateriasService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MateriasServiceImpl implements MateriasService {
    private final MateriasMapper materiasMapper;
    private final MapaMapper mapaMapper;
    private static final Logger logger = LoggerFactory.getLogger(MateriasService.class);

    @Override
    public IPage<MateriaDto> queryMateriasTable(QueryMateriaDto queryDto) {
        Page<MateriaDto> page = new Page<>();
        page.setCurrent(queryDto.getCurrentPage());
        page.setSize(queryDto.getSize());
        return materiasMapper.queryMateriasTable(page, queryDto);
    }

    @Override
    @Transactional
    public void addMateria(MateriaDto2 materiaDto) {
        // Validar que no exista una materia con el mismo código
        Materia existente = materiasMapper.selectById(materiaDto.getCodmat());
        if (existente != null) {
            throw new BadRequestException("Ya existe una materia con el código: " + materiaDto.getCodmat());
        }

        // Validar que la sigla no esté vacía
        if (materiaDto.getCodmat() == null || materiaDto.getCodmat().trim().isEmpty()) {
            throw new BadRequestException("La sigla de la materia es requerida");
        }

        Materia materia = new Materia();
        materia.setCodmat(materiaDto.getCodmat().toUpperCase());
        materia.setNombre(materiaDto.getNombre());
        materia.setCodn(materiaDto.getCodn());
        materia.setEstado(1); // Por defecto activo
        materiasMapper.insert(materia);
        logger.info("Materia creada: {}", materia.getCodmat());
    }

    @Override
    @Transactional
    public void editMateria(MateriaDto2 materiaDto) {
        if (materiaDto.getCodmat() == null || materiaDto.getCodmat().trim().isEmpty()) {
            throw new BadRequestException("El código de la materia es requerido para modificar");
        }

        Materia materia = materiasMapper.selectById(materiaDto.getCodmat());
        if (materia == null) {
            throw new BadRequestException("La materia no existe");
        }

        materia.setNombre(materiaDto.getNombre());
        materia.setCodn(materiaDto.getCodn());
        if (materiaDto.getEstado() != null) {
            materia.setEstado(materiaDto.getEstado());
        }
        materiasMapper.updateById(materia);
        logger.info("Materia modificada: {}", materia.getCodmat());
    }

    @Override
    @Transactional
    public void deleteMateria(String codmat) {
        if (codmat == null || codmat.trim().isEmpty()) {
            throw new BadRequestException("El código de la materia es requerido");
        }

        Materia materia = materiasMapper.selectById(codmat);
        if (materia == null) {
            throw new BadRequestException("La materia no existe");
        }

        // Eliminación lógica
        materia.setEstado(0);
        materiasMapper.updateById(materia);
        logger.info("Materia eliminada lógicamente: {}", materia.getCodmat());
    }

    @Override
    @Transactional
    public void toggleEstadoMateria(String codmat, Integer nuevoEstado) {
        if (codmat == null || codmat.trim().isEmpty()) {
            throw new BadRequestException("El código de la materia es requerido");
        }

        if (nuevoEstado == null || (nuevoEstado != 0 && nuevoEstado != 1)) {
            throw new BadRequestException("El estado debe ser 0 (inactivo) o 1 (activo)");
        }

        Materia materia = materiasMapper.selectById(codmat);
        if (materia == null) {
            throw new BadRequestException("La materia no existe");
        }

        materia.setEstado(nuevoEstado);
        materiasMapper.updateById(materia);
        logger.info("Estado de la materia {} cambiado a: {}", materia.getCodmat(),
                nuevoEstado == 1 ? "Activo" : "Inactivo");
    }

    @Override
    public List<MapaDto> getParalelosByMateria(String codmat) {
        if (codmat == null || codmat.trim().isEmpty()) {
            throw new BadRequestException("El código de la materia es requerido");
        }
        return materiasMapper.getParalelosByMateria(codmat);
    }

    @Override
    @Transactional
    public void addParaleloToMateria(String codmat, Integer codpar, Integer gestion) {
        if (codmat == null || codmat.trim().isEmpty()) {
            throw new BadRequestException("El código de la materia es requerido");
        }
        if (codpar == null) {
            throw new BadRequestException("El código del paralelo es requerido");
        }
        if (gestion == null) {
            throw new BadRequestException("La gestión es requerida");
        }

        // Verificar si ya existe el mapa
        LambdaQueryWrapper<Mapa> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Mapa::getCodmat, codmat)
                .eq(Mapa::getCodpar, codpar)
                .eq(Mapa::getGestion, gestion);
        long count = mapaMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BadRequestException("El paralelo ya está asignado a esta materia en la gestión especificada");
        }

        Mapa mapa = new Mapa();
        mapa.setCodmat(codmat);
        mapa.setCodpar(codpar);
        mapa.setGestion(gestion);
        mapa.setEstado(1);
        mapaMapper.insert(mapa);
        logger.info("Paralelo {} agregado a materia {} en gestión {}", codpar, codmat, gestion);
    }

    @Override
    @Transactional
    public void deleteParaleloFromMateria(String codmat, Integer codpar, Integer gestion) {
        if (codmat == null || codmat.trim().isEmpty()) {
            throw new BadRequestException("El código de la materia es requerido");
        }
        if (codpar == null) {
            throw new BadRequestException("El código del paralelo es requerido");
        }
        if (gestion == null) {
            throw new BadRequestException("La gestión es requerida");
        }

        LambdaQueryWrapper<Mapa> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Mapa::getCodmat, codmat)
                .eq(Mapa::getCodpar, codpar)
                .eq(Mapa::getGestion, gestion);
        mapaMapper.delete(wrapper);
        logger.info("Paralelo {} eliminado de materia {} en gestión {}", codpar, codmat, gestion);
    }
}
