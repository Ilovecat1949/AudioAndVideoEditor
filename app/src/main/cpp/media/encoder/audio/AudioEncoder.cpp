//
// Created by deng on 2024/10/31.
//

#include "AudioEncoder.h"
#include "../../../utils/logger.h"

AudioEncoder::AudioEncoder(Mp4Muxer *muxer)
        : BaseEncoder(muxer, AV_CODEC_ID_AAC) {
}
void AudioEncoder::InitContext(AVCodecContext *codec_ctx) {
    this->m_codec_ctx->codec_id=AV_CODEC_ID_AAC;
    this->m_codec_ctx->codec_type=AVMEDIA_TYPE_AUDIO;
    this->m_codec_ctx->sample_fmt=codec_ctx->sample_fmt ;
    this->m_codec_ctx->sample_rate=codec_ctx->sample_rate;
//    this->m_codec_ctx->channel_layout=codec_ctx->channel_layout;
    av_channel_layout_copy(&(this->m_codec_ctx)->ch_layout, &codec_ctx->ch_layout);
//    this->m_codec_ctx->channels=codec_ctx->channels;
    this->m_codec_ctx->bit_rate=codec_ctx->bit_rate;//64000
    this->m_codec_ctx->profile=codec_ctx->profile;
//    this->m_codec_ctx->frame_size=codec_ctx->frame_size;
//    this->m_codec_ctx->codec_id = AV_CODEC_ID_AAC;
//    this->m_codec_ctx->codec_type = AVMEDIA_TYPE_AUDIO;
//    this->m_codec_ctx->sample_fmt = AV_SAMPLE_FMT_FLTP;
//    this->m_codec_ctx->sample_rate = 44100;
//    this->m_codec_ctx->channel_layout = AV_CH_LAYOUT_STEREO;
//    this->m_codec_ctx->channels = 2;
//    this->m_codec_ctx->bit_rate = 64000;
    InitFrame();
}
void AudioEncoder::InitContext() {
    this->m_codec_ctx->codec_id=AV_CODEC_ID_AAC;
    this->m_codec_ctx->codec_type=AVMEDIA_TYPE_AUDIO;
    this->m_codec_ctx->sample_fmt=m_sample_fmt ;
    this->m_codec_ctx->sample_rate=m_sample_rate;
    av_channel_layout_copy(&(this->m_codec_ctx)->ch_layout, &m_ch_layout);
    this->m_codec_ctx->bit_rate=m_bit_rate;//64000
    this->m_codec_ctx->profile=m_profile;
}
void AudioEncoder::InitFrame() {
//    m_frame = av_frame_alloc();
//    m_frame->nb_samples = 1024;
//    m_frame->format = ENCODE_AUDIO_DEST_FORMAT;
//    m_frame->channel_layout = ENCODE_AUDIO_DEST_CHANNEL_LAYOUT;
//
//    int size = av_samples_get_buffer_size(NULL, ENCODE_AUDIO_DEST_CHANNEL_COUNTS, m_frame->nb_samples,
//                                          ENCODE_AUDIO_DEST_FORMAT, 1);
//    uint8_t *frame_buf = (uint8_t *) av_malloc(size);
//    avcodec_fill_audio_frame(m_frame, ENCODE_AUDIO_DEST_CHANNEL_COUNTS, ENCODE_AUDIO_DEST_FORMAT,
//                             frame_buf, size, 1);
//
//    LOGE("AudioEncoder", "InitFrame size : %d", size)
//    LOGE("AudioEncoder", "frame data size : %d", malloc_usable_size(m_frame->data))
//    LOGE("AudioEncoder", "frame data size1: %d", malloc_usable_size(m_frame->data[0]))
//    LOGE("AudioEncoder", "frame data size2: %d", malloc_usable_size(m_frame->data[1]))
}
int AudioEncoder::ConfigureMuxerStream(Mp4Muxer *muxer, AVCodecContext *ctx) {
    return muxer->AddAudioStream(ctx);
}

//void AudioEncoder::Release() {
//
//}

AudioEncoder::~AudioEncoder() {
    m_muxer->EndAudioStream();
}


