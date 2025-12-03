package taller1.grupo.vueadmin.system.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import taller1.grupo.vueadmin.common.exception.BadRequestException;
import taller1.grupo.vueadmin.system.academico.Nivel;
import taller1.grupo.vueadmin.system.entity.dto.NivelDto;
import taller1.grupo.vueadmin.system.entity.dto.NivelDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryNivelDto;
import taller1.grupo.vueadmin.system.mapper.NivelesMapper;
import taller1.grupo.vueadmin.system.service.NivelesService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class NivelesServiceImpl implements NivelesService {
    private final NivelesMapper nivelesMapper;
    private static final Logger logger = LoggerFactory.getLogger(NivelesService.class);

    @Override
    public IPage<NivelDto> queryNivelesTable(QueryNivelDto queryDto) {
        Page<NivelDto> page = new Page<>();
        page.setCurrent(queryDto.getCurrentPage());
        page.setSize(queryDto.getSize());
        return nivelesMapper.queryNivelesTable(page, queryDto);
    }

    @Override
    @Transactional
    public void addNivel(NivelDto2 nivelDto) {
        // Validar que no exista un nivel con el mismo nombre
        LambdaQueryWrapper<Nivel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Nivel::getNombre, nivelDto.getNombre());
        long count = nivelesMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BadRequestException("Ya existe un nivel con el nombre: " + nivelDto.getNombre());
        }

        Nivel nivel = new Nivel();
        nivel.setNombre(nivelDto.getNombre());
        nivel.setEstado(1); // Por defecto activo
        nivelesMapper.insert(nivel);
        logger.info("Nivel creado: {}", nivel.getNombre());
    }

    @Override
    @Transactional
    public void editNivel(NivelDto2 nivelDto) {
        if (nivelDto.getCodn() == null) {
            throw new BadRequestException("El código del nivel es requerido para modificar");
        }

        Nivel nivel = nivelesMapper.selectById(nivelDto.getCodn());
        if (nivel == null) {
            throw new BadRequestException("El nivel no existe");
        }

        // Validar que no exista otro nivel con el mismo nombre
        LambdaQueryWrapper<Nivel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Nivel::getNombre, nivelDto.getNombre())
                .ne(Nivel::getCodn, nivelDto.getCodn());
        long count = nivelesMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BadRequestException("Ya existe otro nivel con el nombre: " + nivelDto.getNombre());
        }

        nivel.setNombre(nivelDto.getNombre());
        if (nivelDto.getEstado() != null) {
            nivel.setEstado(nivelDto.getEstado());
        }
        nivelesMapper.updateById(nivel);
        logger.info("Nivel modificado: {}", nivel.getNombre());
    }

    @Override
    @Transactional
    public void deleteNivel(Integer codn) {
        if (codn == null) {
            throw new BadRequestException("El código del nivel es requerido");
        }

        Nivel nivel = nivelesMapper.selectById(codn);
        if (nivel == null) {
            throw new BadRequestException("El nivel no existe");
        }

        // Eliminación lógica
        nivel.setEstado(0);
        nivelesMapper.updateById(nivel);
        logger.info("Nivel eliminado lógicamente: {}", nivel.getNombre());
    }

    @Override
    @Transactional
    public void toggleEstadoNivel(Integer codn, Integer nuevoEstado) {
        if (codn == null) {
            throw new BadRequestException("El código del nivel es requerido");
        }

        if (nuevoEstado == null || (nuevoEstado != 0 && nuevoEstado != 1)) {
            throw new BadRequestException("El estado debe ser 0 (inactivo) o 1 (activo)");
        }

        Nivel nivel = nivelesMapper.selectById(codn);
        if (nivel == null) {
            throw new BadRequestException("El nivel no existe");
        }

        nivel.setEstado(nuevoEstado);
        nivelesMapper.updateById(nivel);
        logger.info("Estado del nivel {} cambiado a: {}", nivel.getNombre(),
                nuevoEstado == 1 ? "Activo" : "Inactivo");
    }
}
