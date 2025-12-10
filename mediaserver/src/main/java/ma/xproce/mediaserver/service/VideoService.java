package ma.xproce.mediaserver.service;

import io.grpc.stub.StreamObserver;
import ma.xproce.mediaappgrpc.proto.UploadVideoRequest;
import ma.xproce.mediaappgrpc.proto.VideoIdRequest;
import ma.xproce.mediaappgrpc.proto.VideoServiceGrpc;
import ma.xproce.mediaserver.dao.entities.Creator;
import ma.xproce.mediaserver.dao.entities.Video;
import ma.xproce.mediaserver.dao.repositories.CreatorRepository;
import ma.xproce.mediaserver.dao.repositories.VideoRepository;
import ma.xproce.mediaserver.mappers.CreatorMapper;
import ma.xproce.mediaserver.mappers.VideoMapper;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@GrpcService
@Service
public class VideoService extends VideoServiceGrpc.VideoServiceImplBase {

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private CreatorRepository creatorRepository;

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private CreatorMapper creatorMapper;

    @Override
    public void uploadVideo(UploadVideoRequest request, StreamObserver<ma.xproce.mediaappgrpc.proto.Video> responseObserver) {
        try {
            // Convertir le Creator proto en entité ou le récupérer s'il existe
            ma.xproce.mediaserver.dao.entities.Creator creatorEntity = creatorMapper.fromCreatorProtoToCreatorEntity(request.getCreator());
            
            // Chercher si le créateur existe déjà par email
            Optional<Creator> existingCreator = creatorRepository.findAll().stream()
                    .filter(c -> c.getEmail() != null && c.getEmail().equals(request.getCreator().getEmail()))
                    .findFirst();
            
            if (existingCreator.isPresent()) {
                creatorEntity = existingCreator.get();
            } else {
                // Sauvegarder le nouveau créateur
                creatorEntity = creatorRepository.save(creatorEntity);
            }

            // Convertir la requête en entité Video
            Video videoEntity = videoMapper.fromVideoProtoToVideoEntity(request, creatorEntity);
            
            // Sauvegarder la vidéo
            videoEntity = videoRepository.save(videoEntity);

            // Convertir l'entité en proto Video
            ma.xproce.mediaappgrpc.proto.Video videoProto = videoMapper.fromVideoEntityToVideoProto(videoEntity);

            // Envoyer la réponse
            responseObserver.onNext(videoProto);
            responseObserver.onCompleted();
        } catch (Exception ex) {
            responseObserver.onError(ex);
        }
    }

    @Override
    public void getVideo(VideoIdRequest request, StreamObserver<ma.xproce.mediaappgrpc.proto.Video> responseObserver) {
        try {
            Integer videoId = Integer.parseInt(request.getId());
            Optional<Video> videoEntity = videoRepository.findById(videoId);
            
            if (videoEntity.isPresent()) {
                ma.xproce.mediaappgrpc.proto.Video videoProto = videoMapper.fromVideoEntityToVideoProto(videoEntity.get());
                responseObserver.onNext(videoProto);
                responseObserver.onCompleted();
            } else {
                responseObserver.onError(
                    io.grpc.Status.NOT_FOUND
                        .withDescription("Video with id " + request.getId() + " not found")
                        .asRuntimeException()
                );
            }
        } catch (NumberFormatException e) {
            responseObserver.onError(
                io.grpc.Status.INVALID_ARGUMENT
                    .withDescription("Invalid video id format: " + request.getId())
                    .asRuntimeException()
            );
        } catch (Exception ex) {
            responseObserver.onError(ex);
        }
    }
}
