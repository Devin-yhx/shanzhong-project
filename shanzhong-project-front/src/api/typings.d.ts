declare namespace API {
  type BaseResponseBoolean_ = {
    code?: number
    data?: boolean
    message?: string
  }

  type BaseResponseListOrderSourceVO_ = {
    code?: number
    data?: OrderSourceVO[]
    message?: string
  }

  type BaseResponseListOrderVO_ = {
    code?: number
    data?: OrderVO[]
    message?: string
  }

  type BaseResponseListOutletVO_ = {
    code?: number
    data?: OutletVO[]
    message?: string
  }

  type BaseResponseListPriceTemplateDetailVO_ = {
    code?: number
    data?: PriceTemplateDetailVO[]
    message?: string
  }

  type BaseResponseListProductVO_ = {
    code?: number
    data?: ProductVO[]
    message?: string
  }

  type BaseResponseListStatementDetailVO_ = {
    code?: number
    data?: StatementDetailVO[]
    message?: string
  }

  type BaseResponseLoginUserVO_ = {
    code?: number
    data?: LoginUserVO
    message?: string
  }

  type BaseResponseLong_ = {
    code?: number
    data?: number
    message?: string
  }

  type BaseResponseOrder_ = {
    code?: number
    data?: Order
    message?: string
  }

  type BaseResponseOrderImportResultDTO_ = {
    code?: number
    data?: OrderImportResultDTO
    message?: string
  }

  type BaseResponseOrderSource_ = {
    code?: number
    data?: OrderSource
    message?: string
  }

  type BaseResponsePageBrandVO_ = {
    code?: number
    data?: PageBrandVO_
    message?: string
  }

  type BaseResponsePageOrderSourceVO_ = {
    code?: number
    data?: PageOrderSourceVO_
    message?: string
  }

  type BaseResponsePageOrderVO_ = {
    code?: number
    data?: PageOrderVO_
    message?: string
  }

  type BaseResponsePageOutletMappingVO_ = {
    code?: number
    data?: PageOutletMappingVO_
    message?: string
  }

  type BaseResponsePageOutletVO_ = {
    code?: number
    data?: PageOutletVO_
    message?: string
  }

  type BaseResponsePagePriceTemplateVO_ = {
    code?: number
    data?: PagePriceTemplateVO_
    message?: string
  }

  type BaseResponsePageProductVO_ = {
    code?: number
    data?: PageProductVO_
    message?: string
  }

  type BaseResponsePageStatementVO_ = {
    code?: number
    data?: PageStatementVO_
    message?: string
  }

  type BaseResponsePageUserVO_ = {
    code?: number
    data?: PageUserVO_
    message?: string
  }

  type BaseResponseStatementVO_ = {
    code?: number
    data?: StatementVO
    message?: string
  }

  type BaseResponseString_ = {
    code?: number
    data?: string
    message?: string
  }

  type BaseResponseUser_ = {
    code?: number
    data?: User
    message?: string
  }

  type BaseResponseUserVO_ = {
    code?: number
    data?: UserVO
    message?: string
  }

  type BrandAddRequest = {
    brandName?: string
    status?: number
  }

  type BrandQueryRequest = {
    brandName?: string
    current?: number
    id?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    status?: number
  }

  type BrandUpdateRequest = {
    brandName?: string
    id?: number
    status?: number
  }

  type BrandVO = {
    brandName?: string
    createTime?: string
    editTime?: string
    id?: number
    status?: number
    updateTime?: string
  }

  type deleteOutletMappingUsingDELETEParams = {
    /** id */
    id: number
  }

  type deletePriceTemplateUsingDELETEParams = {
    /** id */
    id: number
  }

  type DeleteRequest = {
    id?: number
  }

  type financeSendUsingPUTParams = {
    /** statementId */
    statementId: number
  }

  type financeWithdrawUsingPUTParams = {
    /** statementId */
    statementId: number
  }

  type getStatementDetailListUsingGETParams = {
    /** statementId */
    statementId: number
  }

  type getStatementDetailUsingGETParams = {
    /** statementId */
    statementId: number
  }

  type getUserByIdUsingGETParams = {
    /** id */
    id?: number
  }

  type getUserVOByIdUsingGETParams = {
    /** id */
    id?: number
  }

  type listPriceTemplateByPageUsingGETParams = {
    applyMonth?: string
    current?: number
    id?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    templateName?: string
  }

  type listPriceTemplateDetailUsingGETParams = {
    /** templateId */
    templateId: number
  }

  type LoginUserVO = {
    createTime?: string
    id?: number
    outletId?: number
    status?: number
    updateTime?: string
    userAvatar?: string
    userName?: string
    userPhone?: string
    userProfile?: string
    userRole?: string
  }

  type Order = {
    applyMonth?: string
    brandName?: string
    contactAddress?: string
    contactPerson?: string
    contactPhone?: string
    createTime?: string
    creatorId?: number
    editTime?: string
    editorId?: number
    financeId?: number
    id?: number
    importBatchNo?: string
    installTime?: string
    isDelete?: number
    matchRemark?: string
    matchStatus?: string
    modelName?: string
    orderNo?: string
    outletId?: number
    outletName?: string
    productId?: number
    quantity?: number
    reconcileStatus?: number
    sourceId?: number
    sourceName?: string
    tempAppliedPrice?: number
    totalAmount?: number
    updateTime?: string
  }

  type OrderAddRequest = {
    applyMonth?: string
    brandName?: string
    contactAddress?: string
    contactPerson?: string
    contactPhone?: string
    financeId?: number
    importBatchNo?: string
    installTime?: string
    matchRemark?: string
    matchStatus?: string
    modelName?: string
    orderNo?: string
    outletId?: number
    outletName?: string
    productId?: number
    quantity?: number
    reconcileStatus?: number
    sourceId?: number
    sourceName?: string
    totalAmount?: number
  }

  type OrderImportErrorDTO = {
    errorMessage?: string
    orderNo?: string
    outletName?: string
    reconcileStatus?: string
    rowNumber?: number
    sourceName?: string
    totalAmount?: number
  }

  type OrderImportRequest = {
    fileBase64?: string
    fileName?: string
  }

  type OrderImportResultDTO = {
    errorList?: OrderImportErrorDTO[]
    failCount?: number
    importBatchNo?: string
    successCount?: number
  }

  type OrderMatchRequest = {
    billMonth?: string
    importBatchNo?: string
    orderIds?: number[]
  }

  type OrderQueryRequest = {
    applyMonth?: string
    brandName?: string
    contactPerson?: string
    createTimeEnd?: string
    createTimeStart?: string
    creatorId?: number
    current?: number
    editorId?: number
    financeId?: number
    importBatchNo?: string
    installTimeEnd?: string
    installTimeStart?: string
    matchStatus?: string
    modelName?: string
    orderNo?: string
    outletId?: number
    pageSize?: number
    productId?: number
    reconcileStatus?: number
    sortField?: string
    sortOrder?: string
    sourceId?: number
  }

  type OrderSource = {
    createTime?: string
    editTime?: string
    id?: number
    sourceName?: string
    status?: number
    updateTime?: string
  }

  type OrderSourceAddRequest = {
    sourceName?: string
    status?: number
  }

  type OrderSourceQueryRequest = {
    current?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    sourceName?: string
    status?: number
  }

  type OrderSourceUpdateRequest = {
    id?: number
    sourceName?: string
    status?: number
  }

  type OrderSourceVO = {
    createTime?: string
    editTime?: string
    id?: number
    sourceName?: string
    status?: number
    statusText?: string
    updateTime?: string
  }

  type OrderUpdateRequest = {
    applyMonth?: string
    brandName?: string
    contactAddress?: string
    contactPerson?: string
    contactPhone?: string
    editorId?: number
    financeId?: number
    id?: number
    importBatchNo?: string
    installTime?: string
    matchRemark?: string
    matchStatus?: string
    modelName?: string
    orderNo?: string
    outletId?: number
    outletName?: string
    productId?: number
    quantity?: number
    reconcileStatus?: number
    sourceId?: number
    sourceName?: string
    totalAmount?: number
  }

  type OrderVO = {
    applyMonth?: string
    brandName?: string
    contactAddress?: string
    contactPerson?: string
    contactPhone?: string
    createTime?: string
    creatorId?: number
    creatorName?: string
    editTime?: string
    editorId?: number
    editorName?: string
    financeId?: number
    financeName?: string
    id?: number
    importBatchNo?: string
    installTime?: string
    matchRemark?: string
    matchStatus?: string
    matchStatusText?: string
    modelName?: string
    orderNo?: string
    outletId?: number
    outletName?: string
    productId?: number
    quantity?: number
    reconcileStatus?: number
    reconcileStatusText?: string
    sourceId?: number
    sourceName?: string
    totalAmount?: number
    updateTime?: string
  }

  type OutletAddRequest = {
    city?: string
    contactPerson?: string
    contactPhone?: string
    outletName?: string
    status?: number
  }

  type outletConfirmUsingPUTParams = {
    /** statementId */
    statementId: number
  }

  type OutletMappingBindRequest = {
    applyMonth?: string
    outletId?: number
    templateId?: number
  }

  type OutletMappingQueryRequest = {
    applyMonth?: string
    bindStatus?: number
    city?: string
    current?: number
    outletName?: string
    pageSize?: number
    sortField?: string
    sortOrder?: string
    templateName?: string
  }

  type OutletMappingVO = {
    applyMonth?: string
    bindTime?: string
    city?: string
    contactPerson?: string
    contactPhone?: string
    mappingId?: number
    outletId?: number
    outletName?: string
    outletStatus?: number
    templateId?: number
    templateName?: string
    templateRemark?: string
    updateTime?: string
  }

  type OutletQueryRequest = {
    city?: string
    contactPerson?: string
    contactPhone?: string
    current?: number
    id?: number
    outletName?: string
    pageSize?: number
    sortField?: string
    sortOrder?: string
    status?: number
  }

  type OutletStatusUpdateRequest = {
    id?: number
    status?: number
  }

  type OutletUpdateRequest = {
    city?: string
    contactPerson?: string
    contactPhone?: string
    id?: number
    outletName?: string
    status?: number
  }

  type OutletVO = {
    city?: string
    contactPerson?: string
    contactPhone?: string
    createTime?: string
    editTime?: string
    id?: number
    outletName?: string
    status?: number
    updateTime?: string
  }

  type PageBrandVO_ = {
    current?: number
    pages?: number
    records?: BrandVO[]
    size?: number
    total?: number
  }

  type PageOrderSourceVO_ = {
    current?: number
    pages?: number
    records?: OrderSourceVO[]
    size?: number
    total?: number
  }

  type PageOrderVO_ = {
    current?: number
    pages?: number
    records?: OrderVO[]
    size?: number
    total?: number
  }

  type PageOutletMappingVO_ = {
    current?: number
    pages?: number
    records?: OutletMappingVO[]
    size?: number
    total?: number
  }

  type PageOutletVO_ = {
    current?: number
    pages?: number
    records?: OutletVO[]
    size?: number
    total?: number
  }

  type PagePriceTemplateVO_ = {
    current?: number
    pages?: number
    records?: PriceTemplateVO[]
    size?: number
    total?: number
  }

  type PageProductVO_ = {
    current?: number
    pages?: number
    records?: ProductVO[]
    size?: number
    total?: number
  }

  type PageStatementVO_ = {
    current?: number
    pages?: number
    records?: StatementVO[]
    size?: number
    total?: number
  }

  type PageUserVO_ = {
    current?: number
    pages?: number
    records?: UserVO[]
    size?: number
    total?: number
  }

  type PriceTemplateAddRequest = {
    applyMonth?: string
    remark?: string
    templateName?: string
  }

  type PriceTemplateDetailBatchSaveRequest = {
    productPriceList?: ProductPriceDTO[]
    templateId?: number
  }

  type PriceTemplateDetailRemoveRequest = {
    productId?: number
    templateId?: number
  }

  type PriceTemplateDetailVO = {
    brandName?: string
    id?: number
    modelName?: string
    productId?: number
    settlementPrice?: number
    templateId?: number
  }

  type PriceTemplateUpdateRequest = {
    applyMonth?: string
    id?: number
    remark?: string
    templateName?: string
  }

  type PriceTemplateVO = {
    applyMonth?: string
    createTime?: string
    editTime?: string
    id?: number
    outletCount?: number
    productCount?: number
    remark?: string
    templateName?: string
    updateTime?: string
  }

  type ProductAddRequest = {
    brandId?: number
    modelName?: string
  }

  type ProductPriceDTO = {
    productId?: number
    settlementPrice?: number
  }

  type ProductQueryRequest = {
    brandId?: number
    brandName?: string
    current?: number
    id?: number
    modelName?: string
    pageSize?: number
    sortField?: string
    sortOrder?: string
    status?: number
  }

  type ProductUpdateRequest = {
    brandId?: number
    id?: number
    modelName?: string
  }

  type ProductVO = {
    brandId?: number
    brandName?: string
    createTime?: string
    editTime?: string
    id?: number
    modelName?: string
    status?: number
    updateTime?: string
  }

  type StatementDetailVO = {
    appliedPrice?: number
    brandName?: string
    createTime?: string
    editTime?: string
    id?: number
    modelName?: string
    orderId?: number
    productId?: number
    quantity?: number
    statementId?: number
    subTotal?: number
    updateTime?: string
  }

  type StatementDisputeRequest = {
    disputeReason?: string
    statementId?: number
  }

  type StatementQueryRequest = {
    billMonth?: string
    current?: number
    outletId?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    statementStatus?: string
  }

  type StatementVO = {
    billMonth?: string
    createTime?: string
    disputeReason?: string
    editTime?: string
    id?: number
    outletId?: number
    outletName?: string
    statementNo?: string
    statementStatus?: string
    statementStatusText?: string
    totalAmount?: number
    updateTime?: string
  }

  type User = {
    createTime?: string
    editTime?: string
    id?: number
    isDelete?: number
    outletId?: number
    status?: number
    updateTime?: string
    userAvatar?: string
    userName?: string
    userPassword?: string
    userPhone?: string
    userProfile?: string
    userRole?: string
  }

  type UserAddRequest = {
    checkPassword?: string
    outletId?: number
    status?: number
    userAvatar?: string
    userName?: string
    userPassword?: string
    userPhone?: string
    userProfile?: string
    userRole?: string
  }

  type UserLoginRequest = {
    userPassword?: string
    userPhone?: string
  }

  type UserQueryRequest = {
    current?: number
    id?: number
    outletId?: number
    outletName?: string
    pageSize?: number
    sortField?: string
    sortOrder?: string
    status?: number
    userName?: string
    userPhone?: string
    userProfile?: string
    userRole?: string
  }

  type UserRegisterRequest = {
    checkPassword?: string
    outletId?: number
    userName?: string
    userPassword?: string
    userPhone?: string
    userRole?: string
  }

  type UserResetPasswordRequest = {
    checkNewPassword?: string
    id?: number
    newPassword?: string
  }

  type UserUpdateRequest = {
    id?: number
    outletId?: number
    status?: number
    userAvatar?: string
    userName?: string
    userPhone?: string
    userProfile?: string
    userRole?: string
  }

  type UserVO = {
    createTime?: string
    id?: number
    outletId?: number
    outletName?: string
    status?: number
    updateTime?: string
    userAvatar?: string
    userName?: string
    userPhone?: string
    userProfile?: string
    userRole?: string
  }
}
